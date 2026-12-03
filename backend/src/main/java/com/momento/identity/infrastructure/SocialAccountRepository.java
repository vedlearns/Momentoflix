package com.momento.identity.infrastructure;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.momento.identity.domain.AuthProvider;
import com.momento.identity.domain.SocialAccount;

public interface SocialAccountRepository extends JpaRepository<SocialAccount, UUID> {

	Optional<SocialAccount> findByProviderAndProviderSubject(AuthProvider provider, String providerSubject);
}
