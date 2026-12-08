
package com.momento.album.api.response;

import java.time.Instant;
import java.util.UUID;

import com.momento.media.domain.MediaType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumMediaResponse {

    private UUID mediaId;

    private String originalFileName;

    private String title;

    private String description;

    private MediaType mediaType;

    private UUID albumId;

    private int position;

    private Instant addedAt;
}
