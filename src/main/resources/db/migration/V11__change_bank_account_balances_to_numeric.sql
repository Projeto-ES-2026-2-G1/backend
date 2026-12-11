ALTER TABLE bank_accounts
    ALTER COLUMN current_balance TYPE NUMERIC
    USING current_balance::NUMERIC,
    ALTER COLUMN initial_balance TYPE NUMERIC
    USING initial_balance::NUMERIC;