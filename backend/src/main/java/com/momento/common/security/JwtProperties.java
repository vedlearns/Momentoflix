package com.momento.common.security;

import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Bound from momento.security.jwt.* — PEM locations are converted to RSA keys by Spring Security. */
@Validated
@ConfigurationProperties(prefix = "momento.security.jwt")
public record JwtProperties(
		@NotBlank String issuer,
		@NotNull Duration accessTokenTtl,
		@NotNull Duration refreshTokenTtl,
		@NotNull RSAPublicKey publicKey,
		@NotNull RSAPrivateKey privateKey) {
}
