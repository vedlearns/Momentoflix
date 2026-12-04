package com.momento.identity.application;
/**
 * Creates an object containing the access token, refresh token, and access token expiry time.
 * This object is passed from the service to the controller as a single unit containing all necessary authentication information which will be used later on.
 */
public record AuthTokens(String accessToken, long expiresInSeconds, String refreshToken) {
}
