CREATE TABLE IF NOT EXISTS atlas.financial_category (
    uuid UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) NOT NULL,
    description TEXT,
    icon VARCHAR(100),
    color VARCHAR(100),
    active BOOLEAN NOT NULL,
    user_uuid UUID NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_financial_category_type CHECK (type IN ('INCOME', 'EXPENSE'))
);

CREATE INDEX IF NOT EXISTS idx_financial_category_user_uuid
    ON atlas.financial_category (user_uuid);

CREATE INDEX IF NOT EXISTS idx_financial_category_type
    ON atlas.financial_category (type);

CREATE INDEX IF NOT EXISTS idx_financial_category_active
    ON atlas.financial_category (active);

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_category_user_name
    ON atlas.financial_category (user_uuid, LOWER(name));
