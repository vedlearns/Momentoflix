CREATE TABLE social_accounts(
    id UUID PRIMARY KEY,
    user_id UUID NOT NUll,
    provider VARCHAR(20) NOT NULL,
    provider_subject VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    created_at TIMESTAMP NOT NULL,

    CONSTRAINT fk_social_account_user
                FOREIGN KEY (user_id)
                            REFERENCES users(id),

    CONSTRAINT uk_social_provider_subject
                            UNIQUE (provider, provider_subject)
);