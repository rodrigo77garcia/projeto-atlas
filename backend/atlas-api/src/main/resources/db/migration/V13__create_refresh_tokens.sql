CREATE TABLE IF NOT EXISTS atlas.refresh_token (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL REFERENCES atlas.users(uuid) ON DELETE CASCADE,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    replaced_by_uuid UUID,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS ix_refresh_token_user_uuid
    ON atlas.refresh_token (user_uuid);
