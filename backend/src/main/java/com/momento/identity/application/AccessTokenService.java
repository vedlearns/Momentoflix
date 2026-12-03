package com.momento.identity.application;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.momento.common.security.JwtConfig;
import com.momento.common.security.JwtProperties;
import com.momento.identity.domain.User;

import lombok.RequiredArgsConstructor;

/** Issues short-lived, signed (RS256) access tokens. Keep claims minimal; never PII (Personally Identifiable Information). */
@Service
@RequiredArgsConstructor
public class AccessTokenService {

	private final JwtEncoder jwtEncoder;
	private final JwtProperties props;
	private final Clock clock;

	public String issue(User user) {
		Instant now = clock.instant();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(props.issuer())
				.subject(user.getId().toString())
				.issuedAt(now)
				.expiresAt(now.plus(props.accessTokenTtl()))
				.id(UUID.randomUUID().toString())
				.claim("roles", List.of(user.getRole().name()))
				.build();
		JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).keyId(JwtConfig.KEY_ID).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public long ttlSeconds() {
		return props.accessTokenTtl().toSeconds();
	}
}
