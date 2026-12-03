package com.momento.identity.infrastructure.oauth;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

/** Allowed OAuth client IDs (token "aud" values) per provider: web, iOS and Android clients each have their own. */
@Validated
@ConfigurationProperties(prefix = "momento.security.oauth")
// Add @NotNull to apple ID once we create it 
public record OAuthProperties(@NotNull @Valid Provider google,  @Valid Provider apple) {

	public record Provider(@NotEmpty List<String> clientIds) {
	}
	
}
