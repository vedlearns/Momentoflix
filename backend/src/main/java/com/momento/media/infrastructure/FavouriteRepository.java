package com.momento.media.infrastructure;

import com.momento.media.domain.Favourite;
import com.momento.media.domain.FavouriteId;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FavouriteRepository extends JpaRepository<Favourite, FavouriteId> {
    Optional<Favourite> findByUser_IdAndMediaItem_Id(
            UUID userId,
            UUID mediaId
    );
    boolean existsByUser_IdAndMediaItem_Id(UUID userId, UUID mediaId);
    Page<Favourite> findByUser_Id(UUID userId, Pageable pageable);
    void deleteByUser_IdAndMediaItem_Id(UUID userId, UUID mediaId);
}
