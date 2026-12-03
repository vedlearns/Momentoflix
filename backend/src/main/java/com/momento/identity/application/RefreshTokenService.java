package com.momento.identity.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.momento.common.security.JwtProperties;
import com.momento.common.exception.InvalidRefreshTokenException;
import com.momento.identity.domain.RefreshToken;
import com.momento.identity.infrastructure.RefreshTokenRepository;

import lombok.RequiredArgsConstructor;

/** Opaque, rotating refresh tokens with reuse detection. */
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

	public record Rotated(UUID userId, String newRawToken) {
	}

	private static final SecureRandom RANDOM = new SecureRandom();

	private final RefreshTokenRepository repository;
	private final JwtProperties props;
	private final Clock clock;

	/** New login => new token family. Returns the raw token (shown to the client once, never stored). */
	@Transactional
	public String issueForLogin(UUID userId) {
		return create(userId, UUID.randomUUID());
	}

	/**
	 * Single-use rotation. Presenting an already-revoked token means it was stolen or replayed,
	 * so the whole family is revoked. noRollbackFor keeps that revocation from being rolled back.
	 */
	@Transactional(noRollbackFor = InvalidRefreshTokenException.class)
	public Rotated rotate(String rawToken) {
		RefreshToken current = repository.findByTokenHash(hash(rawToken))
				.orElseThrow(InvalidRefreshTokenException::new);
		Instant now = clock.instant();

		if (current.isRevoked()) {
			repository.revokeFamily(current.getFamilyId(), now);
			throw new InvalidRefreshTokenException();
		}
		if (current.isExpired(now)) {
			throw new InvalidRefreshTokenException();
		}

		current.revoke(now);
		return new Rotated(current.getUserId(), create(current.getUserId(), current.getFamilyId()));
	}

	/** Logout: kills the whole family of the presented token. Idempotent. */
	@Transactional
	public void revoke(String rawToken) {
		repository.findByTokenHash(hash(rawToken))
				.ifPresent(t -> repository.revokeFamily(t.getFamilyId(), clock.instant()));
	}

	/** Use on password change, suspension, "log out everywhere". */
	@Transactional
	public void revokeAllForUser(UUID userId) {
		repository.revokeAllForUser(userId, clock.instant());
	}

	private String create(UUID userId, UUID familyId) {
		byte[] bytes = new byte[32]; // 256 bits
		RANDOM.nextBytes(bytes);
		String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
		Instant expiresAt = clock.instant().plus(props.refreshTokenTtl());
		repository.save(new RefreshToken(userId, familyId, hash(raw), expiresAt));
		return raw;
	}

	private static String hash(String raw) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			return HexFormat.of().formatHex(digest.digest(raw.getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
