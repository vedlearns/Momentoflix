package com.momento.profile.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfilePreferencesRequest(

        @Schema(
                description = "Preferred language",
                example = "en"
        )
        @Size(
                min = 2,
                max = 10,
                message = "Language must be between 2 and 10 characters"
        )
        @Pattern(
                regexp = "^[a-zA-Z-]+$",
                message = "Language can contain only letters and hyphens"
        )
        String language,

        @Schema(
                description = "Application theme",
                example = "DARK",
                allowableValues = {"LIGHT", "DARK", "SYSTEM"}
        )
        @Pattern(
                regexp = "LIGHT|DARK|SYSTEM",
                message = "Theme must be LIGHT, DARK, or SYSTEM"
        )
        String theme,

        @Schema(
                description = "Email notification preference",
                example = "true"
        )
        Boolean emailNotificationsEnabled,

        @Schema(
                description = "Push notification preference",
                example = "true"
        )
        Boolean pushNotificationsEnabled,

        @Schema(
                description = "Autoplay preference",
                example = "false"
        )
        Boolean autoplayEnabled
) {
}