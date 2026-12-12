CREATE TABLE media_favourites (
    user_id UUID NOT NULL,
    media_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_media_favourites
        PRIMARY KEY (user_id, media_id),

    CONSTRAINT fk_media_favourites_user
        FOREIGN KEY (user_id)
        REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_media_favourites_media
        FOREIGN KEY (media_id)
        REFERENCES media_items(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_media_favourites_user_created
    ON media_favourites(user_id, created_at DESC);

CREATE INDEX idx_media_favourites_media_id
    ON media_favourites(media_id);