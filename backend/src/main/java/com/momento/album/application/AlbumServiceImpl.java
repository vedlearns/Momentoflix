package com.momento.album.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.momento.album.api.request.AddMediaToAlbumRequest;
import com.momento.album.api.request.CreateAlbumRequest;
import com.momento.album.api.request.UpdateAlbumCoverRequest;
import com.momento.album.api.request.UpdateAlbumRequest;
import com.momento.album.api.response.AlbumMediaResponse;
import com.momento.album.api.response.AlbumResponse;
import com.momento.album.domain.Album;
import com.momento.album.domain.AlbumMedia;
import com.momento.album.domain.AlbumMediaId;
import com.momento.album.infrastructure.AlbumMediaRepository;
import com.momento.album.infrastructure.AlbumRepository;
import com.momento.media.domain.MediaItem;
import com.momento.media.infrastructure.MediaItemRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final AlbumMediaRepository albumMediaRepository;
    private final MediaItemRepository mediaItemRepository;

    // CREATE ALBUM
    @Override
    public AlbumResponse createAlbum(
            UUID ownerId,
            CreateAlbumRequest request) {

        if (ownerId == null) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "User authentication is required"
            );
        }

        if (request == null
                || request.getName() == null
                || request.getName().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Album name cannot be empty"
            );
        }

        Album album = new Album(
                ownerId,
                null,
                request.getName().trim(),
                request.getDescription()
        );

        Album savedAlbum = albumRepository.save(album);

        return mapToAlbumResponse(savedAlbum);
    }

    // GET ALL USER ALBUMS
    @Override
    @Transactional(readOnly = true)
    public Page<AlbumResponse> getUserAlbums(
            UUID ownerId,
            Pageable pageable) {

        Page<Album> albums =
                albumRepository.findAllByOwnerIdAndDeletedAtIsNull(
                        ownerId,
                        pageable
                );

        return albums.map(this::mapToAlbumResponse);
    }

    // GET ALBUM BY ID
    @Override
    @Transactional(readOnly = true)
    public AlbumResponse getAlbumById(
            UUID ownerId,
            UUID albumId) {

        Album album = getOwnedAlbum(ownerId, albumId);

        return mapToAlbumResponse(album);
    }

    // UPDATE ALBUM
    @Override
    public AlbumResponse updateAlbum(
            UUID ownerId,
            UUID albumId,
            UpdateAlbumRequest request) {

        Album album = getOwnedAlbum(ownerId, albumId);

        if (request == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Update request cannot be empty"
            );
        }

        String updatedName = request.getName() != null
                ? request.getName().trim()
                : album.getName();

        if (updatedName.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Album name cannot be empty"
            );
        }

        String updatedDescription = request.getDescription() != null
                ? request.getDescription()
                : album.getDescription();

        album.updateDetails(updatedName, updatedDescription);

        Album updatedAlbum = albumRepository.save(album);

        return mapToAlbumResponse(updatedAlbum);
    }

    // DELETE ALBUM
    @Override
    public void deleteAlbum(UUID ownerId, UUID albumId) {

        Album album = getOwnedAlbum(ownerId, albumId);

        // Delete only the associations.
        // Original MediaItem records and S3 files are preserved.
        albumMediaRepository.deleteByAlbumIdAndOwnerId(
                albumId,
                ownerId
        );

        // album.removeCover();
        album.softDelete(Instant.now());

        albumRepository.save(album);
    }

    // ADD MEDIA TO ALBUM
    @Override
    public List<AlbumMediaResponse> addMediaToAlbum(
            UUID ownerId,
            UUID albumId,
            AddMediaToAlbumRequest request) {

        getOwnedAlbum(ownerId, albumId);

        if (request == null
                || request.getMediaIds() == null
                || request.getMediaIds().isEmpty()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one media ID is required"
            );
        }

        List<UUID> mediaIds = request.getMediaIds();

        // Reject duplicate IDs in the same request.
        Set<UUID> uniqueMediaIds = new HashSet<>(mediaIds);

        if (uniqueMediaIds.size() != mediaIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate media IDs found in request"
            );
        }

        List<AlbumMedia> associations = new ArrayList<>();
        List<AlbumMediaResponse> responses = new ArrayList<>();

        // Append new media after the last existing position.
        int nextPosition =
                albumMediaRepository.findMaxPosition(albumId, ownerId) + 1;

        for (UUID mediaId : mediaIds) {

            if (mediaId == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Media ID cannot be null"
                );
            }

            // Validate media ownership and deletion status.
            MediaItem mediaItem = mediaItemRepository
                    .findByIdAndOwnerIdAndDeletedAtIsNull(mediaId, ownerId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Media not found: " + mediaId
                    ));

            AlbumMediaId associationId =
                    new AlbumMediaId(albumId, mediaId);

            // Prevent adding the same media twice to one album.
            if (albumMediaRepository.existsById(associationId)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Media is already present in this album: " + mediaId
                );
            }

            AlbumMedia association = new AlbumMedia(
                    albumId,
                    mediaId,
                    ownerId,
                    nextPosition++
            );

            associations.add(association);
            responses.add(mapToAlbumMediaResponse(mediaItem));
        }

        albumMediaRepository.saveAll(associations);

        return responses;
    }

    // GET MEDIA OF AN ALBUM
    @Override
    @Transactional(readOnly = true)
    public Slice<AlbumMediaResponse> getAlbumMedia(
            UUID ownerId,
            UUID albumId,
            Pageable pageable) {

        getOwnedAlbum(ownerId, albumId);

        Slice<MediaItem> mediaItems =
                albumMediaRepository.findMediaInAlbum(
                        albumId,
                        ownerId,
                        pageable
                );

        return mediaItems.map(this::mapToAlbumMediaResponse);
    }

    // REMOVE MEDIA FROM ALBUM
    @Override
    public void removeMediaFromAlbum(
            UUID ownerId,
            UUID albumId,
            UUID mediaId) {

        Album album = getOwnedAlbum(ownerId, albumId);

        AlbumMediaId associationId =
                new AlbumMediaId(albumId, mediaId);

        AlbumMedia association = albumMediaRepository
                .findById(associationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media is not present in this album"
                ));

        if (!ownerId.equals(association.getOwnerId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Media association not found"
            );
        }

        // Clear cover if the removed media is currently the cover.
        if (mediaId.equals(album.getCoverMediaId())) {
        //     album.removeCover();
            albumRepository.save(album);
        }

        // Delete association only, not the original media.
        albumMediaRepository.delete(association);
    }

    // SET ALBUM COVER
    @Override
    public void setAlbumCover(
            UUID ownerId,
            UUID albumId,
            UpdateAlbumCoverRequest request) {

        Album album = getOwnedAlbum(ownerId, albumId);

        if (request == null || request.getMediaId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Media ID is required"
            );
        }

        UUID mediaId = request.getMediaId();

        // Ensure media belongs to this album.
        AlbumMediaId associationId =
                new AlbumMediaId(albumId, mediaId);

        AlbumMedia association = albumMediaRepository
                .findById(associationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Cover media must belong to this album"
                ));

        if (!ownerId.equals(association.getOwnerId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cover media must belong to this album"
            );
        }

        // Also ensure the media has not been deleted.
        mediaItemRepository
                .findByIdAndOwnerIdAndDeletedAtIsNull(mediaId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Media not found: " + mediaId
                ));

        album.setCover(mediaId);

        albumRepository.save(album);
    }

    // REMOVE ALBUM COVER
    @Override
    public void removeAlbumCover(UUID ownerId, UUID albumId) {

        Album album = getOwnedAlbum(ownerId, albumId);

        // album.removeCover();

        albumRepository.save(album);
    }

    // COMMON METHOD: GET ALBUM WITH OWNER VALIDATION
    private Album getOwnedAlbum(UUID ownerId, UUID albumId) {

        return albumRepository
                .findByIdAndOwnerIdAndDeletedAtIsNull(albumId, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Album not found"
                ));
    }

    // MAP ALBUM TO RESPONSE
    private AlbumResponse mapToAlbumResponse(Album album) {

        AlbumResponse response = new AlbumResponse();

        response.setId(album.getId());
        response.setName(album.getName());
        response.setDescription(album.getDescription());
        response.setCoverMediaId(album.getCoverMediaId());

        response.setTotalMediaCount(
                albumMediaRepository.countByIdAlbumId(album.getId())
        );

        response.setCreatedAt(album.getCreatedAt());
        response.setUpdatedAt(album.getUpdatedAt());

        return response;
    }

    // MAP MEDIA ITEM TO RESPONSE
    private AlbumMediaResponse mapToAlbumMediaResponse(MediaItem mediaItem) {

        AlbumMediaResponse response = new AlbumMediaResponse();

        response.setMediaId(mediaItem.getId());
        response.setOriginalFileName(mediaItem.getOriginalFileName());
        response.setTitle(mediaItem.getTitle());
        response.setDescription(mediaItem.getDescription());
        response.setMediaType(mediaItem.getMediaType());
        // response.setCapturedAt(mediaItem.getCapturedAt());
        // response.setCreatedAt(mediaItem.getCreatedAt());

        return response;
    }
}