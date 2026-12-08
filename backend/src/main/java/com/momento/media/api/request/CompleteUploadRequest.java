package com.momento.media.api.request;

import io.swagger.v3.oas.annotations.media.Schema;

public record CompleteUploadRequest(

        @Schema(
                description = "Optional checksum supplied by the client",
                example = "abc123checksum"
        )
        String checksum
) {
}