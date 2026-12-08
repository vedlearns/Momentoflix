
package com.momento.album.api.response;

import java.time.Instant;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlbumDetailsResponse {

    private UUID id;

    private UUID ownerId;

    private UUID parentAlbumId;

    private String name;

    private String description;

    private UUID coverMediaId;

    private long totalMediaCount;

    private Instant createdAt;

    private Instant updatedAt;
}
