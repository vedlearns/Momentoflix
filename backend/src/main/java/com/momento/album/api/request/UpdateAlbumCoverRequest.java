
package com.momento.album.api.request;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateAlbumCoverRequest {

    @NotNull(message = "Media ID is required")
    private UUID mediaId;
}
