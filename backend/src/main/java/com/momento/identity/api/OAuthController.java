
package com.momento.identity.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.momento.identity.api.dto.AuthResponse;
import com.momento.identity.api.dto.OAuthLoginRequest;
import com.momento.identity.application.OAuthLoginService;
import com.momento.identity.domain.AuthProvider;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/auth/oauth")
@RequiredArgsConstructor
public class OAuthController {

    private final OAuthLoginService oauthLoginService;

    /** POST /api/v1/auth/oauth/google or /api/v1/auth/oauth/apple */
    @PostMapping("/{provider}")
    public ResponseEntity<AuthResponse> login(
            @PathVariable String provider,
            @Valid @RequestBody OAuthLoginRequest request) {

        AuthProvider authProvider = AuthProvider.fromPath(provider);

        if (authProvider == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        AuthResponse response = AuthResponse.from(oauthLoginService.login(
                authProvider,
                request.idToken(),
                request.nonce(),
                request.displayName()
        ));

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
