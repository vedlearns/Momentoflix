package com.momento.media.application;

import com.momento.common.exception.ResourceNotFoundException;
import com.momento.identity.domain.entity.User;
import com.momento.identity.domain.repository.UserRepository;
import com.momento.media.api.response.FavouriteResponse;
import com.momento.media.domain.Favourite;
import com.momento.media.domain.MediaItem;
import com.momento.media.domain.MediaStatus;
import com.momento.media.infrastructure.FavouriteRepository;
import com.momento.media.infrastructure.MediaItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FavouriteServiceImpl
        implements FavouriteService {

    private final UserRepository userRepository;
    private final MediaItemRepository mediaItemRepository;
    private final FavouriteRepository favouriteRepository;

    @Override
    @Transactional
    public void addFavourite(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        MediaItem mediaItem = findUserMedia(
                user.getId(),
                mediaId
        );

        if (mediaItem.getStatus() != MediaStatus.READY) {
            throw new IllegalStateException(
                    "Only READY media can be favourited"
            );
        }

        boolean alreadyFavourite =
                favouriteRepository
                        .existsByUser_IdAndMediaItem_Id(
                                user.getId(),
                                mediaId
                        );

        if (alreadyFavourite) {
            throw new IllegalStateException(
                    "Media is already favourited"
            );
        }

        Favourite favourite = new Favourite(
                user,
                mediaItem
        );

        favouriteRepository.save(favourite);
    }

    @Override
    @Transactional
    public void removeFavourite(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        findUserMedia(user.getId(), mediaId);

        Favourite favourite = favouriteRepository
                .findByUser_IdAndMediaItem_Id(
                        user.getId(),
                        mediaId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Favourite not found"
                ));

        favouriteRepository.delete(favourite);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FavouriteResponse> getFavourites(
            String authenticatedEmail,
            Pageable pageable
    ) {
        User user = findUser(authenticatedEmail);

        return favouriteRepository
                .findByUser_Id(user.getId(), pageable)
                .map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isFavourite(
            String authenticatedEmail,
            UUID mediaId
    ) {
        User user = findUser(authenticatedEmail);

        findUserMedia(user.getId(), mediaId);

        return favouriteRepository
                .existsByUser_IdAndMediaItem_Id(
                        user.getId(),
                        mediaId
                );
    }

    private User findUser(
            String authenticatedEmail
    ) {
        return userRepository
                .findByEmailIgnoreCase(
                        authenticatedEmail.trim()
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Authenticated user not found"
                ));
    }

    private MediaItem findUserMedia(
            UUID userId,
            UUID mediaId
    ) {
        return mediaItemRepository
                .findByIdAndUser_Id(
                        mediaId,
                        userId
                )
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Media not found"
                ));
    }

    private FavouriteResponse toResponse(
            Favourite favourite
    ) {
        MediaItem mediaItem = favourite.getMediaItem();

        return new FavouriteResponse(
                mediaItem.getId(),
                mediaItem.getFileName(),
                mediaItem.getContentType(),
                mediaItem.getMediaType(),
                mediaItem.getFileSize(),
                mediaItem.getStatus(),
                mediaItem.getCreatedAt(),
                favourite.getCreatedAt()
        );
    }
}