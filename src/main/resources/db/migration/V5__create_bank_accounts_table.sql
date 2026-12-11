CREATE TABLE bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(120) NOT NULL,
    financial_institution VARCHAR(120),
    initial_balance DOUBLE PRECISION,
    current_balance DOUBLE PRECISION NOT NULL,
    initial_balance_updated_at TIMESTAMPTZ NOT NULL,
    context VARCHAR(80) NOT NULL,
    user_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT bank_accounts_context_check
        CHECK (context IN ('PERSONAL', 'COMPANY'))
);

CREATE INDEX bank_accounts_user_id_idx ON bank_accounts (user_id);
