-- V9__Account_PF_PPF_Fields.sql
-- Add PF/PPF-specific fields and balance-as-of-date support

ALTER TABLE accounts
    ADD COLUMN uan_number VARCHAR(20) NULL AFTER employer_name,
    ADD COLUMN pf_account_number VARCHAR(30) NULL AFTER uan_number,
    ADD COLUMN balance_as_of_date DATE NULL AFTER pf_account_number;

