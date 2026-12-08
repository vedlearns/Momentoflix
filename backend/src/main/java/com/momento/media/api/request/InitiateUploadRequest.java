package com.momento.media.api.request;

import com.momento.media.domain.MediaType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record InitiateUploadRequest(

        @NotBlank(message = "File name is required")
        @Size(max = 255, message = "File name cannot exceed 255 characters")
        @Schema(example = "profile-photo.png")
        String fileName,

        @NotBlank(message = "Content type is required")
        @Schema(example = "image/png")
        String contentType,

        @NotNull(message = "File size is required")
        @Positive(message = "File size must be greater than zero")
        @Max(value = 524288000L, message = "File size cannot exceed 500 MB")
        @Schema(example = "245678")
        Long fileSize,

        @NotNull(message = "Media type is required")
        @Schema(example = "IMAGE")
        MediaType mediaType
) {
}