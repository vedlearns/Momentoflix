
CREATE TABLE social_accounts (
    id               UUID         PRIMARY KEY,
    user_id          UUID         NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    provider         VARCHAR(20)  NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,
    email            VARCHAR(320),
    created_at       TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT ck_social_accounts_provider CHECK (provider IN ('GOOGLE', 'APPLE'))
);

-- one external identity maps to exactly one user
CREATE UNIQUE INDEX uq_social_accounts_provider_subject ON social_accounts (provider, provider_subject);
CREATE INDEX ix_social_accounts_user_id ON social_accounts (user_id);
