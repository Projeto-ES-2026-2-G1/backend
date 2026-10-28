CREATE TABLE companies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    fantasy_name VARCHAR(120),
    business_type VARCHAR(80) NOT NULL,
    cnpj VARCHAR(14) UNIQUE,
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT companies_cnpj_digits CHECK (cnpj IS NULL OR cnpj ~ '^[0-9]{14}$'),
    CONSTRAINT companies_business_type_check
        CHECK (business_type IN ('COMERCIO', 'SERVICOS', 'INDUSTRIA', 'OUTROS'))
);

CREATE INDEX companies_user_id_idx ON companies (user_id);

CREATE UNIQUE INDEX companies_one_primary_per_user_idx
    ON companies (user_id)
    WHERE is_primary = TRUE;
