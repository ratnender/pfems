-- V3__Account_Extended_Fields.sql
-- Add extended fields to accounts table for FD/RD/PPF/Credit Card support

ALTER TABLE accounts
    ADD COLUMN branch_name VARCHAR(100) NULL AFTER bank_name,
    ADD COLUMN interest_rate DECIMAL(5, 2) NULL AFTER current_balance,
    ADD COLUMN credit_limit DECIMAL(15, 2) NULL AFTER interest_rate,
    ADD COLUMN opening_date DATE NULL AFTER credit_limit,
    ADD COLUMN maturity_date DATE NULL AFTER opening_date,
    ADD COLUMN nominee_name VARCHAR(100) NULL AFTER maturity_date,
    ADD COLUMN notes TEXT NULL AFTER nominee_name;

-- Add indexes for common queries
ALTER TABLE accounts
    ADD KEY idx_accounts_bank_name (bank_name),
    ADD KEY idx_accounts_opening_date (opening_date),
    ADD KEY idx_accounts_maturity_date (maturity_date);

