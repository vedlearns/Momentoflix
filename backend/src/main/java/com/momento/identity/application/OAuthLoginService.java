package com.momento.identity.application;

import java.util.Locale;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.momento.identity.application.IdTokenVerifier.VerifiedIdentity;
import com.momento.identity.domain.AuthProvider;
import com.momento.identity.domain.SocialAccount;
import com.momento.identity.domain.exception.OAuthAuthenticationException;
import com.momento.identity.domain.User;
import com.momento.identity.infrastructure.SocialAccountRepository;
import com.momento.identity.infrastructure.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Social sign-in. Returns the same Momento access/refresh tokens as password login,
 * so the rest of the system never needs to know which provider was used.
 */
@Service
@RequiredArgsConstructor
public class OAuthLoginService {

	private final IdTokenVerifier verifier;
	private final SocialAccountRepository socialAccountsRepo;
	private final UserRepository usersRepo;
	private final AuthService authService;
	private final RefreshTokenService refreshTokenService;

	@Transactional
	public AuthTokens login(AuthProvider provider, String idToken, String nonce, String displayName) {
		VerifiedIdentity identity = verifier.verify(provider, idToken, nonce);

		// Known identity: look up by the provider's stable subject, never by email.
		User user = socialAccountsRepo.findByProviderAndProviderSubject(provider, identity.subject())
				.map(link -> usersRepo.findById(link.getUserId()).orElseThrow(OAuthAuthenticationException::new))
				.orElseGet(() -> linkOrCreate(identity, displayName));

		if (!user.isActive()) {
			throw new OAuthAuthenticationException();
		}
		return authService.issueTokens(user);
	}

	private User linkOrCreate(VerifiedIdentity identity, String displayName) {
		// We only trust an email address the provider itself says it verified.
		if (identity.email() == null || identity.email().isBlank() || !identity.emailVerified()) {
			throw new OAuthAuthenticationException();
		}
		String email = identity.email().trim().toLowerCase(Locale.ROOT);

		try {
			User user = usersRepo.findByEmailIgnoreCase(email)
					.map(this::takeOverIfUnverified)
					.orElseGet(() -> createUser(email, displayName));
			user.markEmailVerified();
			usersRepo.saveAndFlush(user);
			socialAccountsRepo.saveAndFlush(
					new SocialAccount(user.getId(), identity.provider(), identity.subject(), email));
			return user;
		} catch (DataIntegrityViolationException e) { // concurrent first sign-in; client can simply retry
			throw new OAuthAuthenticationException();
		}
	}

	/**
	 * Pre-hijacking defence: an account created with email+password has an UNVERIFIED email, so an attacker
	 * could have registered the victim's address in advance. Once the real owner proves the email via the
	 * provider, we drop the old password and revoke every session created before this moment.
	 */
	private User takeOverIfUnverified(User existing) {
		if (!existing.isEmailVerified()) {
			existing.setPasswordHash(null);
			refreshTokenService.revokeAllForUser(existing.getId());
		}
		return existing;
	}

	private User createUser(String email, String displayName) {
		return usersRepo.saveAndFlush(new User(email, null, resolveDisplayName(email, displayName)));
	}


	/**
 * Resolves the display name for a new user.
 *
 * If the requested display name is null or blank, the part of the email
 * before '@' is used as the default display name.
 *
 * Leading and trailing whitespace is removed from the requested name.
 * The final display name is limited to 100 characters to match the
 * maximum length of the database column.
 *
 * @param email the user's verified email address
 * @param requested the optional display name provided by the client
 * @return the resolved display name, with a maximum length of 100 characters
 */
	private static String resolveDisplayName(String email, String requested) {
		String name = requested == null ? "" : requested.strip();
		if (name.isEmpty()) {
			name = email.substring(0, email.indexOf('@'));
		}
		return name.length() > 100 ? name.substring(0, 100) : name;
	}
}
