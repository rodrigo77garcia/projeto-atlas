CREATE TABLE IF NOT EXISTS atlas.vehicle (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    nickname VARCHAR(100) NOT NULL,
    plate VARCHAR(20),
    brand VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    manufacture_year INTEGER NOT NULL,
    model_year INTEGER NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    average_consumption_km_per_liter NUMERIC(10, 2) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_vehicle_fuel_type CHECK (
        fuel_type IN ('GASOLINE', 'ETHANOL', 'FLEX', 'DIESEL', 'HYBRID', 'ELECTRIC', 'CNG', 'OTHER')
    ),
    CONSTRAINT chk_vehicle_manufacture_year CHECK (manufacture_year >= 1950),
    CONSTRAINT chk_vehicle_model_year CHECK (model_year >= manufacture_year),
    CONSTRAINT chk_vehicle_average_consumption CHECK (average_consumption_km_per_liter > 0)
);

CREATE INDEX IF NOT EXISTS idx_vehicle_user_uuid
    ON atlas.vehicle (user_uuid);

CREATE INDEX IF NOT EXISTS idx_vehicle_active
    ON atlas.vehicle (active);

CREATE INDEX IF NOT EXISTS idx_vehicle_fuel_type
    ON atlas.vehicle (fuel_type);

CREATE UNIQUE INDEX IF NOT EXISTS ux_vehicle_user_plate
    ON atlas.vehicle (user_uuid, plate);
