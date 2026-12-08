package com.momento.media.api.response;

import com.momento.media.domain.MediaStatus;

import java.time.Instant;
import java.util.UUID;

public record UploadResponse(
        UUID mediaId,
        String uploadUrl,
        MediaStatus status,
        Instant expiresAt
) {
}