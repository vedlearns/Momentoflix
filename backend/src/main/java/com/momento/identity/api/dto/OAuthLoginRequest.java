package com.momento.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * From google to backend, after the authentication is done on the client side, the client sends this request to the backend.	
 * 
 * idToken: the OpenID Connect ID token from Google / Apple.
 * nonce: the random value the client generated before starting the sign-in.
 * displayName: optional; Apple only returns the name on the very first sign-in, and only to the client.
 */
public record OAuthLoginRequest(
		@NotBlank @Size(max = 4096) String idToken,
		@NotBlank @Size(min = 16, max = 128) String nonce,
		@Size(max = 100) String displayName) {

	@Override
	public String toString() { // never log tokens
		return "OAuthLoginRequest[]";
	}
}
