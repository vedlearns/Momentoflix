package com.momento.media.api.response;

import java.time.Instant;

public record MediaDownloadResponse(
        String downloadUrl,
        Instant expiresAt
) {
}