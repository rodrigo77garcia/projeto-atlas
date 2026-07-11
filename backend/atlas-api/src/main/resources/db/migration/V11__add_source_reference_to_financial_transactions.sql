ALTER TABLE atlas.financial_transaction
    ADD COLUMN IF NOT EXISTS source_reference_type VARCHAR(50),
    ADD COLUMN IF NOT EXISTS source_reference_uuid UUID,
    ADD COLUMN IF NOT EXISTS source_event_id UUID;

CREATE INDEX IF NOT EXISTS idx_financial_transaction_source_reference
    ON atlas.financial_transaction (source_reference_type, source_reference_uuid);

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_transaction_user_source_reference
    ON atlas.financial_transaction (user_uuid, source_reference_type, source_reference_uuid)
    WHERE source_reference_type IS NOT NULL
      AND source_reference_uuid IS NOT NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_transaction_source_event_id
    ON atlas.financial_transaction (source_event_id)
    WHERE source_event_id IS NOT NULL;
