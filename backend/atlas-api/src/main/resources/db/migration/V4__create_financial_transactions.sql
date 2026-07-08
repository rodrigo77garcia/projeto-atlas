CREATE TABLE IF NOT EXISTS atlas.financial_transaction (
    uuid UUID PRIMARY KEY,
    user_uuid UUID NOT NULL,
    category_uuid UUID NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    type VARCHAR(20) NOT NULL,
    source VARCHAR(20) NOT NULL,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    description VARCHAR(255),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT chk_financial_transaction_amount_positive CHECK (amount > 0),
    CONSTRAINT chk_financial_transaction_type CHECK (type IN ('INCOME', 'EXPENSE')),
    CONSTRAINT chk_financial_transaction_source CHECK (source IN ('MANUAL', 'DRIVER', 'RECOVERY', 'SYSTEM', 'IMPORT'))
);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_user_uuid
    ON atlas.financial_transaction (user_uuid);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_category_uuid
    ON atlas.financial_transaction (category_uuid);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_type
    ON atlas.financial_transaction (type);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_source
    ON atlas.financial_transaction (source);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_occurred_at
    ON atlas.financial_transaction (occurred_at);

CREATE INDEX IF NOT EXISTS idx_financial_transaction_active
    ON atlas.financial_transaction (active);
