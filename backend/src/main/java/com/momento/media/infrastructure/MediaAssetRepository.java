package com.momento.media.infrastructure;

import com.momento.media.domain.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    List<MediaAsset> findByMediaItem_Id(UUID mediaId);
    void deleteByMediaItem_Id(UUID mediaId);
}
