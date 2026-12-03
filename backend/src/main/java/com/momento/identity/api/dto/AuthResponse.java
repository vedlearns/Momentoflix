package com.momento.identity.api.dto;

import com.momento.identity.application.AuthTokens;

public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn) {

	public static AuthResponse from(AuthTokens t) {
		return new AuthResponse(t.accessToken(), t.refreshToken(), "Bearer", t.expiresInSeconds());
	}
}
/**
 * Represents the authentication response sent from the backend to the frontend
 * after a successful login or token refresh.
 *
 * It contains:
 * - accessToken: Used to access protected Momento APIs.
 * - refreshToken: Used to get a new access token when the current one expires.
 * - tokenType: Specifies the token type, usually "Bearer".
 * - expiresIn: The time in seconds after which the access token expires.
 *
 * The from() method converts the internal AuthTokens object into
 * an AuthResponse object that can be returned as a JSON response.
 * 
 * 
 * ye bs jo JWT jana hoga usko wrap krke bhej rha
 Lekin ye sirf JWT nahi bhej raha, balki JWT + Refresh Token + unki related information
  ko ek response object mein wrap karke frontend ko bhej raha hai.
 */