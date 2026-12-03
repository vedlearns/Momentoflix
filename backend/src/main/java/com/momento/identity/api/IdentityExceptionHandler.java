package com.momento.identity.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.momento.common.exception.EmailAlreadyExistsException;
import com.momento.common.exception.InvalidCredentialsException;
import com.momento.common.exception.InvalidRefreshTokenException;
import com.momento.identity.domain.exception.OAuthAuthenticationException;

/** Move these into your global handler in common.exception if you already have one. */
@RestControllerAdvice(basePackageClasses = AuthController.class)
public class IdentityExceptionHandler {

	@ExceptionHandler(EmailAlreadyExistsException.class)
	ProblemDetail emailExists() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Email is already registered.");
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	ProblemDetail invalidCredentials() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
	}

	@ExceptionHandler(InvalidRefreshTokenException.class)
	ProblemDetail invalidRefresh() {
		return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Refresh token is invalid or expired.");
	}

	@ExceptionHandler(OAuthAuthenticationException.class)
    ProblemDetail oauthFailed() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Social sign-in failed.");
    }

}
