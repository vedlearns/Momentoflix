package com.momento.identity.application;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.momento.identity.domain.User;
import com.momento.identity.domain.UserStatus;
import com.momento.identity.infrastructure.UserRepository;

import lombok.RequiredArgsConstructor;

/** Used only by the password login flow (DaoAuthenticationProvider). */
// Finds User from repo , for auntentication
@Service
@RequiredArgsConstructor
public class IdentityUserDetailsService implements UserDetailsService {

	private final UserRepository users;

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
		User user = users.findByEmailIgnoreCase(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		// OAuth-only accounts (no password) cannot use password login.
		if (user.getPasswordHash() == null) {
			throw new UsernameNotFoundException("User not found");
		}

		return org.springframework.security.core.userdetails.User.builder()
				.username(user.getEmail())
				.password(user.getPasswordHash())
				.roles(user.getRole().name())
				.disabled(user.getStatus() != UserStatus.ACTIVE)
				.build();
	}
}
