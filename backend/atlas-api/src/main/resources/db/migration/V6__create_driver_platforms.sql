CREATE TABLE IF NOT EXISTS atlas.driver_platform (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_driver_platform_user_uuid
    ON atlas.driver_platform (user_uuid);

CREATE INDEX IF NOT EXISTS idx_driver_platform_active
    ON atlas.driver_platform (active);

CREATE UNIQUE INDEX IF NOT EXISTS ux_driver_platform_user_name
    ON atlas.driver_platform (user_uuid, LOWER(name));
