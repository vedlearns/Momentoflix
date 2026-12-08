package com.momento.album.application;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;

import com.momento.album.api.request.AddMediaToAlbumRequest;
import com.momento.album.api.request.CreateAlbumRequest;
import com.momento.album.api.request.UpdateAlbumRequest;
import com.momento.album.api.request.UpdateAlbumCoverRequest;
import com.momento.album.api.response.AlbumMediaResponse;
import com.momento.album.api.response.AlbumResponse;

public interface AlbumService {

    AlbumResponse createAlbum(UUID ownerId, CreateAlbumRequest request);

    Page<AlbumResponse> getUserAlbums(UUID ownerId, Pageable pageable);

    AlbumResponse getAlbumById(UUID ownerId, UUID albumId);

    AlbumResponse updateAlbum(
            UUID ownerId,
            UUID albumId,
            UpdateAlbumRequest request
    );

    void deleteAlbum(UUID ownerId, UUID albumId);

    List<AlbumMediaResponse> addMediaToAlbum(
            UUID ownerId,
            UUID albumId,
            AddMediaToAlbumRequest request
    );

    Slice<AlbumMediaResponse> getAlbumMedia(
            UUID ownerId,
            UUID albumId,
            Pageable pageable
    );

    void removeMediaFromAlbum(UUID ownerId, UUID albumId, UUID mediaId);

    void setAlbumCover(
            UUID ownerId,
            UUID albumId,
            UpdateAlbumCoverRequest request
    );

    void removeAlbumCover(UUID ownerId, UUID albumId);
}