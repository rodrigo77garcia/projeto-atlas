CREATE TABLE IF NOT EXISTS atlas.driver_profile (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL UNIQUE REFERENCES atlas.users(uuid) ON DELETE CASCADE,
    work_mode VARCHAR(20) NOT NULL,
    weekly_hours INTEGER NOT NULL,
    city VARCHAR(120),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);
