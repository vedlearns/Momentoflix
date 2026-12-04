package com.momento.identity.infrastructure.oauth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import com.momento.identity.application.IdTokenVerifier;
import com.momento.identity.domain.AuthProvider;
import com.momento.identity.domain.exception.OAuthAuthenticationException;

/**
 * Verifies Google and Apple ID tokens.
 * Checks the token signature, issuer, audience, expiry, and nonce.
 * Account linking and creation are handled by OAuthLoginService.
 */
public class JwksIdTokenVerifier implements IdTokenVerifier {

    // Logger used to record token verification failures without exposing sensitive information.
    private static final Logger log = LoggerFactory.getLogger(JwksIdTokenVerifier.class);

    // Stores a separate JWT decoder for each authentication provider.
    private final Map<AuthProvider, JwtDecoder> decoders;

    // Initializes decoders for Google and Apple using their JWKS URLs, issuers, and client IDs.
    public JwksIdTokenVerifier(OAuthProperties props) {
        this.decoders = Map.of(
                AuthProvider.GOOGLE, decoder(
                        "https://www.googleapis.com/oauth2/v3/certs",
                        Set.of("https://accounts.google.com", "accounts.google.com"),
                        props.google().clientIds()),
                AuthProvider.APPLE, decoder(
                        "https://appleid.apple.com/auth/keys",
                        Set.of("https://appleid.apple.com"),
                        props.apple().clientIds()));
    }

    @Override
    public VerifiedIdentity verify(AuthProvider provider, String idToken, String expectedNonce) {
        Jwt jwt;
        try {
            // Selects the decoder for the given provider and verifies the ID token.
            jwt = decoders.get(provider).decode(idToken);
        } catch (JwtException e) {
            // Logs the failure type without logging the actual ID token.
            log.warn("{} ID token rejected: {}", provider, e.getClass().getSimpleName());
            throw new OAuthAuthenticationException();
        }

        // Checks whether the nonce in the token matches the nonce received from the client.
        if (!nonceMatches(jwt.getClaimAsString("nonce"), expectedNonce)) {
            log.warn("{} ID token rejected: nonce mismatch", provider);
            throw new OAuthAuthenticationException();
        }

        // Gets the provider's unique identifier for the user.
        String subject = jwt.getSubject();
        if (subject == null || subject.isBlank()) {
            throw new OAuthAuthenticationException();
        }

        // Google sends a boolean, while Apple may send the string "true".
        boolean emailVerified = Boolean.parseBoolean(String.valueOf(jwt.getClaim("email_verified")));

        // Returns the verified identity details to the calling service.
        return new VerifiedIdentity(provider, subject, jwt.getClaimAsString("email"), emailVerified);
    }

    // Creates and configures a JWT decoder for a specific provider.
    private static JwtDecoder decoder(String jwkSetUri, Set<String> issuers, List<String> audiences) {

        // Uses the provider's public keys from its JWKS endpoint to verify token signatures.
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri)
                .jwsAlgorithm(SignatureAlgorithm.RS256) // Allows only the RS256 signing algorithm.
                .build();

        // Validates that the token was issued by the expected provider.
        OAuth2TokenValidator<Jwt> issuerValidator = jwt -> issuers.contains(jwt.getClaimAsString("iss"))
                ? OAuth2TokenValidatorResult.success()
                : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "bad issuer", null));

        // Validates that the token was issued for one of our configured client applications.
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {
            List<String> aud = jwt.getAudience();
            return aud != null && !Collections.disjoint(aud, audiences)
                    ? OAuth2TokenValidatorResult.success()
                    : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token", "bad audience", null));
        };

        // Combines all token validations:
        // 1. Checks whether the token has expired or is not yet valid.
        // 2. Checks whether the issuer is trusted.
        // 3. Checks whether the audience matches our application.
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(), issuerValidator, audienceValidator));
        return decoder;
    }

    /**
     * Compares the nonce received from the client with the nonce inside the ID token.
     * Google returns the raw nonce, while Apple native flows may return its SHA-256 hex value.
     * Both formats are accepted here using constant-time comparison.
     */
    private static boolean nonceMatches(String claim, String rawNonce) {
        if (claim == null || rawNonce == null || rawNonce.isBlank()) {
            return false;
        }

        // Converts the nonce values into byte arrays for secure comparison.
        byte[] actual = claim.getBytes(StandardCharsets.UTF_8);

        // Checks whether the token contains the original nonce.
        boolean raw = MessageDigest.isEqual(actual, rawNonce.getBytes(StandardCharsets.UTF_8));

        // Checks whether the token contains the SHA-256 hash of the original nonce.
        boolean hashed = MessageDigest.isEqual(actual, sha256Hex(rawNonce).getBytes(StandardCharsets.UTF_8));

        // Returns true if either comparison matches.
        return raw || hashed;
    }

    // Generates the SHA-256 hash of a value and returns it as a hexadecimal string.
    private static String sha256Hex(String value) {
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 should always be available in a standard Java environment.
            throw new IllegalStateException(e);
        }
    }
}