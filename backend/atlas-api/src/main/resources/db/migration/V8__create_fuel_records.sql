CREATE TABLE IF NOT EXISTS atlas.fuel_record (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    vehicle_uuid UUID NOT NULL,
    liters NUMERIC(10, 3) NOT NULL,
    price_per_liter NUMERIC(19, 3) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL,
    odometer_km NUMERIC(12, 2) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    full_tank BOOLEAN NOT NULL,
    notes VARCHAR(255),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_fuel_record_liters CHECK (liters > 0),
    CONSTRAINT chk_fuel_record_price_per_liter CHECK (price_per_liter > 0),
    CONSTRAINT chk_fuel_record_total_amount CHECK (total_amount > 0),
    CONSTRAINT chk_fuel_record_odometer CHECK (odometer_km >= 0)
);

CREATE INDEX IF NOT EXISTS idx_fuel_record_user_uuid
    ON atlas.fuel_record (user_uuid);

CREATE INDEX IF NOT EXISTS idx_fuel_record_vehicle_uuid
    ON atlas.fuel_record (vehicle_uuid);

CREATE INDEX IF NOT EXISTS idx_fuel_record_occurred_at
    ON atlas.fuel_record (occurred_at);

CREATE INDEX IF NOT EXISTS idx_fuel_record_active
    ON atlas.fuel_record (active);
