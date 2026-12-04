package com.momento.identity.domain;

import java.util.Locale;

// checks the url , whether it is google or apple and returns the enum value
public enum AuthProvider {
	GOOGLE,
	APPLE;

	/** Parses the URL segment ("google" / "apple"); returns null when unsupported. */
	public static AuthProvider fromPath(String value) {
		if (value == null) {
			return null;
		}
		try {
			return valueOf(value.toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
}
