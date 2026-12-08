package com.momento.profile.api.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
        @Schema(
                description = "User Display name",
                example = "Shaurya"
        )
        @Size(
                min = 2,
                max = 100,
                message = "Display name must not be between 2 and 100 characters"
        )
        @Pattern(
                regexp = ".*\\S.*",
                message = "Display name cannot contain only spaces"
        )
        String displayName
) {
}
