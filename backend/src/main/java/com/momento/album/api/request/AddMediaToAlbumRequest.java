
package com.momento.album.api.request;

import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddMediaToAlbumRequest {

    @NotEmpty(message = "Media IDs cannot be empty")
    private List<@NotNull UUID> mediaIds;
}
