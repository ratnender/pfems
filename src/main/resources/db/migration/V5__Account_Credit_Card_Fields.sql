-- V5__Account_Credit_Card_Fields.sql
-- Add credit card-specific fields to accounts table

ALTER TABLE accounts
    ADD COLUMN card_network VARCHAR(20) NULL AFTER foreclosure_charges,
    ADD COLUMN card_last_four_digits VARCHAR(4) NULL AFTER card_network,
    ADD COLUMN card_expiry_date DATE NULL AFTER card_last_four_digits,
    ADD COLUMN outstanding_amount DECIMAL(15, 2) NULL AFTER card_expiry_date,
    ADD COLUMN total_due_amount DECIMAL(15, 2) NULL AFTER outstanding_amount,
    ADD COLUMN minimum_due_amount DECIMAL(15, 2) NULL AFTER total_due_amount,
    ADD COLUMN available_credit_limit DECIMAL(15, 2) NULL AFTER minimum_due_amount,
    ADD COLUMN billing_cycle_day INT NULL AFTER available_credit_limit,
    ADD COLUMN payment_due_day INT NULL AFTER billing_cycle_day,
    ADD COLUMN next_payment_due_date DATE NULL AFTER payment_due_day,
    ADD COLUMN annual_fee DECIMAL(15, 2) NULL AFTER next_payment_due_date,
    ADD COLUMN reward_points BIGINT NULL AFTER annual_fee,
    ADD COLUMN card_holder_name VARCHAR(100) NULL AFTER reward_points;

-- Add indexes for credit card queries
ALTER TABLE accounts
    ADD KEY idx_accounts_card_network (card_network),
    ADD KEY idx_accounts_next_payment_due_date (next_payment_due_date);

