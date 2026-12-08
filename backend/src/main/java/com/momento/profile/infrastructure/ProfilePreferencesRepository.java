package com.momento.profile.infrastructure;

import com.momento.profile.domain.ProfilePreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfilePreferencesRepository extends
        JpaRepository<ProfilePreferences, UUID> {
    Optional<ProfilePreferences> findByUserId(UUID userId);
}
