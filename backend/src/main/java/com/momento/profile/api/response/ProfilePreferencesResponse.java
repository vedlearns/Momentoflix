package com.momento.profile.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Authenticated user's profile preferences")
public record ProfilePreferencesResponse(

        @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
        UUID userId,

        @Schema(example = "en")
        String language,

        @Schema(example = "DARK")
        String theme,

        @Schema(example = "true")
        boolean emailNotificationsEnabled,

        @Schema(example = "true")
        boolean pushNotificationsEnabled,

        @Schema(example = "false")
        boolean autoplayEnabled,

        @Schema(example = "2026-12-03T10:30:00")
        LocalDateTime createdAt,

        @Schema(example = "2026-12-03T10:30:00")
        LocalDateTime updatedAt
) {
}