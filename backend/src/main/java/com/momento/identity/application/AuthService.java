package com.momento.identity.application;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.momento.common.exception.EmailAlreadyExistsException;
import com.momento.common.exception.InvalidCredentialsException;
import com.momento.common.exception.InvalidRefreshTokenException;
import com.momento.identity.domain.User;
import com.momento.identity.infrastructure.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Single place that turns "this user is authenticated" into tokens.
 * Future OAuth2 login success handlers should call issueTokens(user) too.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository users;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final AccessTokenService accessTokenService;
	private final RefreshTokenService refreshTokenService;

	@Transactional
	public AuthTokens register(String email, String rawPassword, String displayName) {
		String normalized = normalize(email);
		if (users.existsByEmailIgnoreCase(normalized)) {
			throw new EmailAlreadyExistsException();
		}
		User user;
		try {
			user = users.saveAndFlush(new User(normalized, passwordEncoder.encode(rawPassword), displayName.trim()));
		} catch (DataIntegrityViolationException e) { // lost a race against the unique lower(email) index
			throw new EmailAlreadyExistsException();
		}
		return issueTokens(user);
	}

	/** Deliberately not @Transactional: failed logins must not hold a DB transaction. */
	public AuthTokens login(String email, String rawPassword) {
		String normalized = normalize(email);
		try {
			authenticationManager.authenticate(
					UsernamePasswordAuthenticationToken.unauthenticated(normalized, rawPassword));
		} catch (AuthenticationException e) {
			// Same error for unknown email / wrong password / suspended: no account enumeration.
			throw new InvalidCredentialsException();
		}
		User user = users.findByEmailIgnoreCase(normalized).orElseThrow(InvalidCredentialsException::new);
		return issueTokens(user);
	}

	/** Not @Transactional on purpose: reuse-detection revocation inside rotate() must commit. */
	public AuthTokens refresh(String rawRefreshToken) {
		RefreshTokenService.Rotated rotated = refreshTokenService.rotate(rawRefreshToken);
		User user = users.findById(rotated.userId())
				// .filter(User::isActive)
				.orElseThrow(InvalidRefreshTokenException::new);
		return new AuthTokens(accessTokenService.issue(user), accessTokenService.ttlSeconds(), rotated.newRawToken());
	}

	public void logout(String rawRefreshToken) {
		refreshTokenService.revoke(rawRefreshToken);
	}

	public AuthTokens issueTokens(User user) {
		return new AuthTokens(
				accessTokenService.issue(user),
				accessTokenService.ttlSeconds(),
				refreshTokenService.issueForLogin(user.getId()));
	}

	private static String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}
}
