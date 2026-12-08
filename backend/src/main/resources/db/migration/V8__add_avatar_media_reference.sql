ALTER TABLE users
    ADD COLUMN avatar_media_id UUID NULL;

ALTER TABLE users
    ADD CONSTRAINT fk_users_avatar_media
        FOREIGN KEY (avatar_media_id)
        REFERENCES media_items(id)
        ON DELETE SET NULL;

CREATE INDEX idx_users_avatar_media_id
    ON users(avatar_media_id);