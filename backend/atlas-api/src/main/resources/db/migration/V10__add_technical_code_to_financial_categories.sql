ALTER TABLE atlas.financial_category
    ADD COLUMN IF NOT EXISTS technical_code VARCHAR(100);

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_category_user_technical_code
    ON atlas.financial_category (user_uuid, technical_code)
    WHERE technical_code IS NOT NULL;
