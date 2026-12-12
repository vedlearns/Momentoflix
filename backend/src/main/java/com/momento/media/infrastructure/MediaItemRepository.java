package com.momento.media.infrastructure;

import com.momento.media.domain.MediaItem;
import com.momento.media.domain.MediaStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;
@Repository
public interface MediaItemRepository  extends JpaRepository<MediaItem, UUID>, JpaSpecificationExecutor<MediaItem> {
    Page<MediaItem> findByUser_Id(UUID userId, Pageable pageable);
    Optional<MediaItem> findByIdAndUser_Id(
            UUID mediaId,
            UUID userId
    );

    Optional<MediaItem> findByIdAndUser_IdAndStatus(
            UUID mediaId,
            UUID userId,
            MediaStatus status
    );
    Page<MediaItem> findByUser_IdAndStatus(UUID userId,
                                           MediaStatus status,
                                           Pageable pageable);
}
