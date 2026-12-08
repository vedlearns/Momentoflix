package com.momento.media.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import javax.print.attribute.standard.Media;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "media_assets",
        indexes = {
                @Index(name = "idex_media_assets_media_id", columnList = "media_id")
        }
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MediaAsset {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "media_id",
    nullable = false,
    foreignKey = @ForeignKey(name = "fk_media_assets_media"))
    private MediaItem mediaItem;

    @Enumerated(EnumType.STRING)
    @Column(name = "asset_type", nullable = false, length = 30)
    private AssetType assetType;

    @Column(name = "s3_key", nullable = false, unique = true, length = 500)
    private String s3Key;

    @Column(name = "content_type", nullable = false, length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public MediaAsset(
            MediaItem mediaItem,
            AssetType assetType,
            String s3Key,
            String contentType,
            Long fileSize
    ){
        this.mediaItem = mediaItem;
        this.assetType = assetType;
        this.s3Key = s3Key;
        this.contentType = contentType;
        this.fileSize = fileSize;
    }
}
