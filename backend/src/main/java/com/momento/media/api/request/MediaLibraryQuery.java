package com.momento.media.api.request;

import com.momento.media.domain.MediaType;

import java.time.LocalDateTime;

public record MediaLibraryQuery(
        String search,
        MediaType mediaType,
        LocalDateTime fromDate,
        LocalDateTime toDate,
        Long minSize,
        Long maxSize
) {
}
