package com.momento.profile.api;

import com.momento.profile.api.request.AssociateAvatarRequest;
import com.momento.profile.api.request.UpdateProfilePreferencesRequest;
import com.momento.profile.api.request.UpdateProfileRequest;
import com.momento.profile.api.response.ProfilePreferencesResponse;
import com.momento.profile.api.response.ProfileResponse;
import com.momento.profile.application.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
@Tag(
        name = "Profile",
        description = "Authenticated user Profile and preferences APIs"
)
public class ProfileController {
    private final ProfileService profileService;

    @GetMapping
    @Operation(summary = "Get authenticated user's profile")
    public ResponseEntity<ProfileResponse> getProfile(Authentication authentication) {
        return ResponseEntity.ok(profileService.getProfile(authentication.getName()));
    }
    @GetMapping("/preferences")
    @Operation(summary = "Get authenticated user's preferences")
    public ResponseEntity<ProfilePreferencesResponse> getPreferences(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                profileService.getPreferences(authentication.getName())
        );
    }
    @PatchMapping
    @Operation(summary = "Update authenticated user's profile")
    public ResponseEntity<ProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request
    ) {
        return ResponseEntity.ok(
                profileService.updateProfile(
                        authentication.getName(),
                        request
                )
        );
    }
    @PatchMapping("/preferences")
    @Operation(summary = "Update Authenticated user's preferences")
    public ResponseEntity<ProfilePreferencesResponse> updatePreferences(Authentication authentication, @Valid @RequestBody UpdateProfilePreferencesRequest request){
        return ResponseEntity.ok(profileService.updatePreferences(authentication.getName(),request));
    }
    @PostMapping("/avatar")
    @Operation(summary = "Associated a media image as profile avatar")
    public ResponseEntity<ProfileResponse> associateAvatar(
            Authentication authentication,
            @Valid @RequestBody AssociateAvatarRequest request
    ){
        return ResponseEntity.ok(profileService.associateAvatar(authentication.getName(),request));
    }
    @DeleteMapping("/avatar")
    @Operation(summary = "Remove profile avatar")
    public ResponseEntity<ProfileResponse> removeAvatar(
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                profileService.removeAvatar(
                        authentication.getName()
                )
        );
    }
    
}
