-- V10__Salary_LTA_OtherAllowance_PF_LinkedAccount.sql
-- Add LTA and Other Allowance to salary CTC components
-- Add linked bank account support for PF accounts

ALTER TABLE accounts
    ADD COLUMN lta DECIMAL(15, 2) NULL AFTER hra,
    ADD COLUMN other_allowance DECIMAL(15, 2) NULL AFTER lta,
    ADD COLUMN linked_bank_account_id BIGINT NULL AFTER pf_account_number;

-- FK: linked_bank_account_id → accounts(id) (nullable self-reference)
ALTER TABLE accounts
    ADD CONSTRAINT fk_linked_bank_account
    FOREIGN KEY (linked_bank_account_id) REFERENCES accounts(id)
    ON DELETE SET NULL;

