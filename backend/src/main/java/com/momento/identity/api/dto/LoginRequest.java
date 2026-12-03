package com.momento.identity.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(
		@NotBlank @Size(max = 320) String email,
		@NotBlank @Size(max = 72) String password) {

		// Intentionally overriding toString() to avoid logging the password.
		//  This is a security measure to prevent sensitive information from being exposed in logs.
	@Override
	public String toString() {
		return "LoginRequest[email=" + email + "]";
	}
}
