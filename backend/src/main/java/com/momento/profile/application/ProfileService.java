package com.momento.profile.application;

import com.momento.profile.api.request.AssociateAvatarRequest;
import com.momento.profile.api.request.UpdateProfilePreferencesRequest;
import com.momento.profile.api.request.UpdateProfileRequest;
import com.momento.profile.api.response.ProfilePreferencesResponse;
import com.momento.profile.api.response.ProfileResponse;

public interface ProfileService {

    ProfileResponse getProfile(String authenticatedEmail);

    ProfileResponse updateProfile(
            String authenticatedEmail,
            UpdateProfileRequest request
    );

    ProfileResponse associateAvatar(
            String authenticatedEmail,
            AssociateAvatarRequest request
    );

    ProfileResponse removeAvatar(
            String authenticatedEmail
    );

    ProfilePreferencesResponse getPreferences(
            String authenticatedEmail
    );

    ProfilePreferencesResponse updatePreferences(
            String authenticatedEmail,
            UpdateProfilePreferencesRequest request
    );

}
