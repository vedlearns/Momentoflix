package com.momento.media.api.response;

import com.momento.media.domain.MediaStatus;
import com.momento.media.domain.MediaType;

import java.time.LocalDateTime;
import java.util.UUID;

public record MediaDetailsResponse(
        UUID mediaId,
        String fileName,
        String contentType,
        MediaType mediaType,
        Long fileSize,
        MediaStatus status,
        String s3Key,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}