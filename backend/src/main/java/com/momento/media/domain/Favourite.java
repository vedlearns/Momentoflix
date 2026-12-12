package com.momento.media.domain;

import com.momento.identity.domain.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import javax.print.attribute.standard.Media;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "media_favourites",
        indexes = {
                @Index(
                        name = "idx_media_favourites_users_created",
                        columnList = "user_id, created_at"
                ),
                @Index(
                        name = "idx_media_favourites_media_id",
                        columnList = "media_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Favourite {
    @EmbeddedId
    private FavouriteId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("userId")
    @JoinColumn(
            name = "user_id",
            nullable = false
    )
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId("mediaId")
    @JoinColumn(
            name = "media_id",
            nullable = false
    )
    private MediaItem mediaItem;

    @CreationTimestamp
    @Column(name = "created_at",
    nullable = false,
    updatable = false
    )
    private LocalDateTime createdAt;

    public Favourite(
            User user,
            MediaItem mediaItem
    ){
        this.user = user;
        this.mediaItem = mediaItem;
        this.id = new FavouriteId(
                user.getId(),
                mediaItem.getId()
        );
    }
}
