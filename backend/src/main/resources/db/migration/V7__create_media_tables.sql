CREATE TABLE media_items (
                             id UUID PRIMARY KEY,
                             user_id UUID NOT NULL,

                             file_name VARCHAR(255) NOT NULL,
                             content_type VARCHAR(100) NOT NULL,
                             media_type VARCHAR(20) NOT NULL,
                             file_size BIGINT NOT NULL,

                             s3_key VARCHAR(500) NOT NULL UNIQUE,
                             status VARCHAR(30) NOT NULL,

                             created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                             updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                             CONSTRAINT fk_media_items_user
                                 FOREIGN KEY (user_id)
                                     REFERENCES users(id)
                                     ON DELETE CASCADE,

                             CONSTRAINT chk_media_items_type
                                 CHECK (media_type IN ('IMAGE', 'VIDEO')),

                             CONSTRAINT chk_media_items_status
                                 CHECK (status IN (
                                                   'PENDING_UPLOAD',
                                                   'UPLOADING',
                                                   'PROCESSING',
                                                   'READY',
                                                   'FAILED',
                                                   'DELETING'
                                     ))
);

CREATE INDEX idx_media_items_user_id
    ON media_items(user_id);

CREATE INDEX idx_media_items_status
    ON media_items(status);

CREATE TABLE media_assets (
                              id UUID PRIMARY KEY,
                              media_id UUID NOT NULL,

                              asset_type VARCHAR(30) NOT NULL,
                              s3_key VARCHAR(500) NOT NULL UNIQUE,
                              content_type VARCHAR(100) NOT NULL,
                              file_size BIGINT NOT NULL,

                              created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                              CONSTRAINT fk_media_assets_media
                                  FOREIGN KEY (media_id)
                                      REFERENCES media_items(id)
                                      ON DELETE CASCADE,

                              CONSTRAINT chk_media_assets_type
                                  CHECK (asset_type IN ('ORIGINAL', 'THUMBNAIL', 'POSTER'))
);

CREATE INDEX idx_media_assets_media_id
    ON media_assets(media_id);