package com.momento.album.infrastructure;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.momento.album.domain.AlbumMedia;
import com.momento.album.domain.AlbumMediaId;
import com.momento.media.domain.MediaItem;

public interface AlbumMediaRepository
        extends JpaRepository<AlbumMedia, AlbumMediaId> {

    @Query("""
            select coalesce(max(am.position), -1)
            from AlbumMedia am
            where am.id.albumId = :albumId
              and am.ownerId = :ownerId
            """)
    int findMaxPosition(
            @Param("albumId") UUID albumId,
            @Param("ownerId") UUID ownerId);

    @Query("""
            select m
            from AlbumMedia am
            join MediaItem m on m.id = am.id.mediaItemId
            where am.id.albumId = :albumId
              and am.ownerId = :ownerId
              and m.ownerId = :ownerId
              and m.deletedAt is null
            order by am.position asc, am.addedAt asc
            """)
    Slice<MediaItem> findMediaInAlbum(
            @Param("albumId") UUID albumId,
            @Param("ownerId") UUID ownerId,
            Pageable pageable);

    @Query("""
            select am.id.albumId
            from AlbumMedia am
            where am.id.mediaItemId = :mediaItemId
              and am.ownerId = :ownerId
            """)
    List<UUID> findAlbumIdsByMediaItemId(
            @Param("mediaItemId") UUID mediaItemId,
            @Param("ownerId") UUID ownerId);

    long countByIdAlbumId(UUID albumId);

    boolean existsById(AlbumMediaId id);

    @Modifying
    @Transactional
    @Query("""
            delete from AlbumMedia am
            where am.id.albumId = :albumId
              and am.ownerId = :ownerId
            """)
    void deleteByAlbumIdAndOwnerId(
            @Param("albumId") UUID albumId,
            @Param("ownerId") UUID ownerId);
}