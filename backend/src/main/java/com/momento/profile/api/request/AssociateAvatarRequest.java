package com.momento.profile.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record AssociateAvatarRequest(
        @NotNull(message = "Media ID is required")
        @Schema(
                description = "Ready image media ID to associated as avatar",
                example = "550e8400-e29b-41d4-a716-446655440000"
        )
        UUID mediaId
) {
}
