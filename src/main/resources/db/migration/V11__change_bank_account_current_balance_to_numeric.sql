ALTER TABLE bank_accounts
    ALTER COLUMN current_balance TYPE NUMERIC
    USING current_balance::NUMERIC;