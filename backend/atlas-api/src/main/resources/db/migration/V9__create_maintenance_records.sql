CREATE TABLE IF NOT EXISTS atlas.maintenance_record (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    vehicle_uuid UUID NOT NULL,
    maintenance_type VARCHAR(30) NOT NULL,
    description VARCHAR(255),
    amount NUMERIC(19, 2) NOT NULL,
    odometer_km NUMERIC(12, 2) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    next_service_odometer_km NUMERIC(12, 2),
    next_service_date TIMESTAMP WITH TIME ZONE,
    workshop VARCHAR(100),
    notes VARCHAR(255),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_maintenance_record_type CHECK (
        maintenance_type IN (
            'OIL_CHANGE',
            'FILTER',
            'BRAKES',
            'TIRES',
            'BATTERY',
            'SUSPENSION',
            'ENGINE',
            'TRANSMISSION',
            'INSPECTION',
            'OTHER'
        )
    ),
    CONSTRAINT chk_maintenance_record_amount CHECK (amount > 0),
    CONSTRAINT chk_maintenance_record_odometer CHECK (odometer_km >= 0),
    CONSTRAINT chk_maintenance_record_next_service_odometer CHECK (
        next_service_odometer_km IS NULL OR next_service_odometer_km >= odometer_km
    )
);

CREATE INDEX IF NOT EXISTS idx_maintenance_record_user_uuid
    ON atlas.maintenance_record (user_uuid);

CREATE INDEX IF NOT EXISTS idx_maintenance_record_vehicle_uuid
    ON atlas.maintenance_record (vehicle_uuid);

CREATE INDEX IF NOT EXISTS idx_maintenance_record_type
    ON atlas.maintenance_record (maintenance_type);

CREATE INDEX IF NOT EXISTS idx_maintenance_record_occurred_at
    ON atlas.maintenance_record (occurred_at);

CREATE INDEX IF NOT EXISTS idx_maintenance_record_active
    ON atlas.maintenance_record (active);
