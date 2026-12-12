package com.momento.media.application;

import com.momento.media.api.response.FavouriteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface FavouriteService {
    void addFavourite(String authenticationEmail,
                      UUID mediaId);

    void removeFavourite(String authenticationEmail,
                          UUID mediaId);
    Page<FavouriteResponse> getFavourites(
            String authenticatedEmail,
            Pageable  pageable
    );
    boolean isFavourite(
            String authenticatedEmail,
            UUID mediaId
    );
}
