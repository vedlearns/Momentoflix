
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
public class AlbumResponse {

    private UUID id;

    private String name;

    private String description;

    private UUID coverMediaId;

    private long totalMediaCount;

    private Instant createdAt;

    private Instant updatedAt;
}
