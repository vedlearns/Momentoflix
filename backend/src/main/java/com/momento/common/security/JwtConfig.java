package com.momento.common.security;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

	/** Bump on key rotation (and publish both public keys during the overlap). */
	public static final String KEY_ID = "momento-key-1";

	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}

	@Bean
	JwtEncoder jwtEncoder(JwtProperties props) {
		RSAKey jwk = new RSAKey.Builder(props.publicKey())
				.privateKey(props.privateKey())
				.keyID(KEY_ID)
				.build();
		return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(jwk)));
	}

	@Bean
	JwtDecoder jwtDecoder(JwtProperties props) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(props.publicKey()).build();
		// validates signature + exp/nbf (default) + issuer
		decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(props.issuer()));
		return decoder;
	}
}
