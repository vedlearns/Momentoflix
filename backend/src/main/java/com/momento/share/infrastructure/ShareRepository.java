
package com.momento.share.infrastructure;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.momento.share.domain.SharePermission;

import com.momento.share.domain.Share;

@Repository
public interface ShareRepository extends JpaRepository<Share, UUID> {

    // --------------------------------------------------
    // 1. PUBLIC LINK VALIDATION
    // --------------------------------------------------

    /**
     * Finds an active public share using its SHA-256 token hash.
     */
    @Query("""
            select s from Share s
            where s.tokenHash = :tokenHash
              and s.revokedAt is null
              and (s.expiresAt is null or s.expiresAt > :now)
            """)
    Optional<Share> findActiveByTokenHash(
            @Param("tokenHash") String tokenHash,
            @Param("now") Instant now
    );


    // --------------------------------------------------
    // 2. SHARES CREATED BY OWNER
    // --------------------------------------------------

    /**
     * Fetch all shares created by an owner.
     */
    List<Share> findByOwnerId(UUID ownerId);

    /**
     * Fetch all non-revoked shares created by an owner.
     */
    List<Share> findByOwnerIdAndRevokedAtIsNullOrderByCreatedAtDesc(
            UUID ownerId
    );

    /**
     * Find a particular share belonging to an owner.
     */
    Optional<Share> findByIdAndOwnerId(
            UUID id,
            UUID ownerId
    );

    /**
     * Find active shares of a particular media item.
     */
    List<Share> findByOwnerIdAndMediaItemIdAndRevokedAtIsNull(
            UUID ownerId,
            UUID mediaItemId
    );

    /**
     * Find active shares of a particular album.
     */
    List<Share> findByOwnerIdAndAlbumIdAndRevokedAtIsNull(
            UUID ownerId,
            UUID albumId
    );


    // --------------------------------------------------
    // 3. SHARES RECEIVED BY USER
    // --------------------------------------------------

    /**
     * Fetch all shares received by a user.
     */
    List<Share> findByRecipientUserId(UUID recipientUserId);

    /**
     * Fetch active shares received by a user.
     * Supports pagination.
     */
    @Query("""
            select s from Share s
            where s.recipientUserId = :userId
              and s.revokedAt is null
              and (s.expiresAt is null or s.expiresAt > :now)
            order by s.createdAt desc
            """)
    Slice<Share> findActiveSharedWithUser(
            @Param("userId") UUID userId,
            @Param("now") Instant now,
            Pageable pageable
    );


    // --------------------------------------------------
    // 4. MEDIA ACCESS VALIDATION
    // --------------------------------------------------

    /**
     * Checks whether a registered user can access a media item
     * through a direct share or an album share.
     *
     * Album sharing includes media items associated with that
     * album through AlbumMedia.
     *
     * Nested child albums are not included.
     */
    @Query("""
            select count(s) > 0 from Share s
            where s.recipientUserId = :userId
              and s.revokedAt is null
              and (s.expiresAt is null or s.expiresAt > :now)
              and (
                    s.mediaItemId = :mediaItemId
                    or s.albumId in (
                        select am.id.albumId
                        from AlbumMedia am
                        where am.id.mediaItemId = :mediaItemId
                    )
              )
            """)
    boolean hasActiveAccessToMedia(
            @Param("userId") UUID userId,
            @Param("mediaItemId") UUID mediaItemId,
            @Param("now") Instant now
    );
    
    @Query("""
            select count(s) > 0 from Share s
            where s.recipientUserId = :userId
              and s.permission = com.momento.share.domain.SharePermission.DOWNLOAD
              and s.revokedAt is null
              and (s.expiresAt is null or s.expiresAt > :now)
              and (
                    s.mediaItemId = :mediaItemId
                    or s.albumId in (
                        select am.id.albumId
                        from AlbumMedia am
                        where am.id.mediaItemId = :mediaItemId
                    )
              )
            """)
    boolean hasActiveDownloadAccessToMedia(
            @Param("userId") UUID userId,
            @Param("mediaItemId") UUID mediaItemId,
            @Param("now") Instant now
    );


    // --------------------------------------------------
    // 5. FIND SHARES BY MEDIA OR ALBUM
    // --------------------------------------------------

    List<Share> findByMediaItemId(UUID mediaItemId);

    List<Share> findByAlbumId(UUID albumId);

}
