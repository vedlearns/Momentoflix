package com.momento.common.exception;
public class InvalidRefreshTokenException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public InvalidRefreshTokenException() {
		super("InvalidRefreshToken");
	}
}
