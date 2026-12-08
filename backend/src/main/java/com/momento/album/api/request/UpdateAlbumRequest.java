
package com.momento.album.api.request;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateAlbumRequest {

    @Size(min = 1, max = 255, message = "Album name must be between 1 and 255 characters")
    private String name;

    private String description;
}
