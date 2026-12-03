package com.momento.identity.infrastructure.oauth;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.momento.identity.application.IdTokenVerifier;

@Configuration
@EnableConfigurationProperties(OAuthProperties.class)
public class OAuthConfig {

	@Bean
	IdTokenVerifier idTokenVerifier(OAuthProperties props) {
		return new JwksIdTokenVerifier(props);
	}
}
