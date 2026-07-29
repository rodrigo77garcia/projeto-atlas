CREATE TABLE IF NOT EXISTS atlas.financial_account (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL REFERENCES atlas.users(uuid) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    initial_balance NUMERIC(19, 2) NOT NULL,
    current_balance NUMERIC(19, 2) NOT NULL,
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_account_user_name_active
    ON atlas.financial_account (user_uuid, LOWER(name)) WHERE active = true;
