CREATE TABLE profile_preferences (
                                     user_id UUID PRIMARY KEY,

                                     language VARCHAR(10) NOT NULL DEFAULT 'en',
                                     theme VARCHAR(20) NOT NULL DEFAULT 'SYSTEM',

                                     email_notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
                                     push_notifications_enabled BOOLEAN NOT NULL DEFAULT TRUE,
                                     autoplay_enabled BOOLEAN NOT NULL DEFAULT TRUE,

                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                                     CONSTRAINT fk_profile_preferences_user
                                         FOREIGN KEY (user_id)
                                             REFERENCES users(id)
                                             ON DELETE CASCADE,

                                     CONSTRAINT chk_profile_preferences_theme
                                         CHECK (theme IN ('LIGHT', 'DARK', 'SYSTEM'))
);