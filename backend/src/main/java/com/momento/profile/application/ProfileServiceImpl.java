package com.momento.profile.application;

import com.momento.common.exception.ResourceNotFoundException;
import com.momento.identity.domain.entity.User;
import com.momento.identity.domain.repository.UserRepository;
import com.momento.profile.api.request.UpdateProfilePreferencesRequest;
import com.momento.profile.api.request.UpdateProfileRequest;
import com.momento.profile.api.response.ProfilePreferencesResponse;
import com.momento.profile.api.response.ProfileResponse;
import com.momento.profile.domain.ProfilePreferences;
import com.momento.profile.infrastructure.ProfilePreferencesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.momento.media.domain.MediaItem;
import com.momento.media.domain.MediaStatus;
import com.momento.media.domain.MediaType;
import com.momento.media.infrastructure.MediaItemRepository;
import com.momento.profile.api.request.AssociateAvatarRequest;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository userRepository;
    private final ProfilePreferencesRepository preferencesRepository;
    private final MediaItemRepository mediaItemRepository;

    @Override
    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String authenticatedEmail) {
        User user = findUser(authenticatedEmail);
        return toProfileResponse(user);
    }

    @Override
    @Transactional
    public ProfileResponse updateProfile(
            String authenticatedEmail,
            UpdateProfileRequest request
    ) {
        User user = findUser(authenticatedEmail);

        if (request.displayName() != null) {
            user.setName(request.displayName().trim());
        }

        User savedUser = userRepository.save(user);
        return toProfileResponse(savedUser);
    }

    @Override
    @Transactional
    public ProfilePreferencesResponse getPreferences(
            String authenticatedEmail
    ) {
        User user = findUser(authenticatedEmail);
        ProfilePreferences preferences = getOrCreatePreferences(user);

        return toPreferencesResponse(preferences);
    }

    @Override
    @Transactional
    public ProfilePreferencesResponse updatePreferences(
            String authenticatedEmail,
            UpdateProfilePreferencesRequest request
    ) {
        User user = findUser(authenticatedEmail);
        ProfilePreferences preferences = getOrCreatePreferences(user);

        if (request.language() != null) {
            preferences.setLanguage(request.language().trim());
        }

        if (request.theme() != null) {
            preferences.setTheme(request.theme().trim().toUpperCase());
        }

        if (request.emailNotificationsEnabled() != null) {
            preferences.setEmailNotificationsEnabled(
                    request.emailNotificationsEnabled()
            );
        }

        if (request.pushNotificationsEnabled() != null) {
            preferences.setPushNotificationsEnabled(
                    request.pushNotificationsEnabled()
            );
        }

        if (request.autoplayEnabled() != null) {
            preferences.setAutoplayEnabled(
                    request.autoplayEnabled()
            );
        }

        ProfilePreferences savedPreferences =
                preferencesRepository.save(preferences);

        return toPreferencesResponse(savedPreferences);
    }
    @Override
    @Transactional
    public ProfileResponse associateAvatar(
            String authenticatedEmail,
            AssociateAvatarRequest request
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = mediaItemRepository
                .findByIdAndUser_Id(
                        request.mediaId(),
                        user.getId()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found or does not belong to user"
                ));

        if (mediaItem.getStatus() != MediaStatus.READY) {
            throw new IllegalArgumentException(
                    "Only READY media can be used as avatar"
            );
        }

        if (mediaItem.getMediaType() != MediaType.IMAGE) {
            throw new IllegalArgumentException(
                    "Only image media can be used as avatar"
            );
        }

        user.setAvatarMediaId(mediaItem.getId());

        return toProfileResponse(userRepository.save(user));
    }
    @Override
    @Transactional
    public ProfileResponse removeAvatar(
            String authenticatedEmail
    ) {
        User user = findUser(authenticatedEmail);

        user.setAvatarMediaId(null);

        return toProfileResponse(userRepository.save(user));
    }
    

    private User findUser(String authenticatedEmail) {
        return userRepository.findByEmailIgnoreCase(authenticatedEmail.trim())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Authenticated user not found")
                );
    }

    private ProfilePreferences getOrCreatePreferences(User user) {
        return preferencesRepository.findByUserId(user.getId())
                .orElseGet(() ->
                        preferencesRepository.save(
                                new ProfilePreferences(user)
                        )
                );
    }

    private ProfileResponse toProfileResponse(User user) {
        return new ProfileResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getAvatarMediaId(),
                user.getCreatedAt()
        );
    }

    private ProfilePreferencesResponse toPreferencesResponse(
            ProfilePreferences preferences
    ) {
        return new ProfilePreferencesResponse(
                preferences.getUserId(),
                preferences.getLanguage(),
                preferences.getTheme(),
                preferences.isEmailNotificationsEnabled(),
                preferences.isPushNotificationsEnabled(),
                preferences.isAutoplayEnabled(),
                preferences.getCreatedAt(),
                preferences.getUpdatedAt()
        );
    }
}