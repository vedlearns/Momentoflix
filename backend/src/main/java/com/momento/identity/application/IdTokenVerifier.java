package com.momento.identity.application;

import com.momento.identity.domain.AuthProvider;

/** Port: verifies a provider-issued OpenID Connect ID token. Implementation lives in infrastructure. */
public interface IdTokenVerifier {

	/** @throws com.momento.identity.domain.OAuthAuthenticationException if anything about the token is wrong */
	VerifiedIdentity verify(AuthProvider provider, String idToken, String expectedNonce);

	record VerifiedIdentity(AuthProvider provider, String subject, String email, boolean emailVerified) {
	}
}
