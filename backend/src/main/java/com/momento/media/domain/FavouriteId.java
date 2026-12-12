package com.momento.media.domain;

import jakarta.persistence.Embeddable;
import jakarta.persistence.NamedEntityGraph;
import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class FavouriteId implements Serializable {
    private UUID userId;
    private UUID mediaId;
}

