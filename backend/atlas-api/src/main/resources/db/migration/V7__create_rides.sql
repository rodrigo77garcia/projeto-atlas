CREATE TABLE IF NOT EXISTS atlas.ride (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    vehicle_uuid UUID NOT NULL,
    platform_uuid UUID NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    finished_at TIMESTAMP WITH TIME ZONE,
    distance_km NUMERIC(10, 2) NOT NULL,
    gross_amount NUMERIC(19, 2) NOT NULL,
    tips_amount NUMERIC(19, 2) NOT NULL,
    toll_amount NUMERIC(19, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    notes VARCHAR(255),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_ride_status CHECK (status IN ('STARTED', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT chk_ride_distance CHECK (distance_km >= 0),
    CONSTRAINT chk_ride_gross_amount CHECK (gross_amount >= 0),
    CONSTRAINT chk_ride_tips_amount CHECK (tips_amount >= 0),
    CONSTRAINT chk_ride_toll_amount CHECK (toll_amount >= 0),
    CONSTRAINT chk_ride_finished_after_started CHECK (finished_at IS NULL OR finished_at > started_at),
    CONSTRAINT chk_ride_completed_finished_at CHECK (status <> 'COMPLETED' OR finished_at IS NOT NULL)
);

CREATE INDEX IF NOT EXISTS idx_ride_user_uuid
    ON atlas.ride (user_uuid);

CREATE INDEX IF NOT EXISTS idx_ride_vehicle_uuid
    ON atlas.ride (vehicle_uuid);

CREATE INDEX IF NOT EXISTS idx_ride_platform_uuid
    ON atlas.ride (platform_uuid);

CREATE INDEX IF NOT EXISTS idx_ride_status
    ON atlas.ride (status);

CREATE INDEX IF NOT EXISTS idx_ride_started_at
    ON atlas.ride (started_at);

CREATE INDEX IF NOT EXISTS idx_ride_finished_at
    ON atlas.ride (finished_at);

CREATE INDEX IF NOT EXISTS idx_ride_active
    ON atlas.ride (active);
