package com.momento.profile.api.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;
import java.util.UUID;

@Schema(description = "Authenticated user's profile")
public record ProfileResponse(

        @Schema(example = "550e8400-e29b-41d4-a716-446655440000")
        UUID userId,

        @Schema(example = "shaurya@example.com")
        String email,

        @Schema(example = "Shaurya")
        String displayName,

        @Schema(
                description = "Associated media ID. Null until Media Module is connected.",
                example = "550e8400-e29b-41d4-a716-446655440001"
        )
        UUID avatarMediaId,

        @Schema(example = "2026-12-03T10:30:00")
        LocalDateTime accountCreatedAt
) {
}