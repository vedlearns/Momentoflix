package com.momento.identity.domain.exception;

/** Any social sign-in failure. Deliberately carries no detail that could help an attacker. */
public class OAuthAuthenticationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public OAuthAuthenticationException() {
		super("OAuthAuthentication");
	}
}
