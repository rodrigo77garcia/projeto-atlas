DROP INDEX IF EXISTS atlas.ux_financial_category_user_name;

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_category_user_manual_name
    ON atlas.financial_category (user_uuid, LOWER(name))
    WHERE technical_code IS NULL;

CREATE UNIQUE INDEX IF NOT EXISTS ux_financial_category_user_technical_code
    ON atlas.financial_category (user_uuid, technical_code)
    WHERE technical_code IS NOT NULL;
