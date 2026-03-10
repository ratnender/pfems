-- V4__Account_Loan_Fields.sql
-- Add loan-specific fields to accounts table for Auto Loan, Home Loan, Personal Loan, etc.

ALTER TABLE accounts
    ADD COLUMN loan_type VARCHAR(30) NULL AFTER notes,
    ADD COLUMN lender_name VARCHAR(100) NULL AFTER loan_type,
    ADD COLUMN loan_amount DECIMAL(15, 2) NULL AFTER lender_name,
    ADD COLUMN outstanding_balance DECIMAL(15, 2) NULL AFTER loan_amount,
    ADD COLUMN emi_amount DECIMAL(15, 2) NULL AFTER outstanding_balance,
    ADD COLUMN loan_start_date DATE NULL AFTER emi_amount,
    ADD COLUMN loan_end_date DATE NULL AFTER loan_start_date,
    ADD COLUMN next_emi_due_date DATE NULL AFTER loan_end_date,
    ADD COLUMN loan_term_months INT NULL AFTER next_emi_due_date,
    ADD COLUMN balance_tenure_months INT NULL AFTER loan_term_months,
    ADD COLUMN emi_day_of_month INT NULL AFTER balance_tenure_months,
    ADD COLUMN processing_fee DECIMAL(15, 2) NULL AFTER emi_day_of_month,
    ADD COLUMN foreclosure_charges DECIMAL(5, 2) NULL AFTER processing_fee;

-- Add indexes for loan queries
ALTER TABLE accounts
    ADD KEY idx_accounts_loan_type (loan_type),
    ADD KEY idx_accounts_next_emi_due_date (next_emi_due_date),
    ADD KEY idx_accounts_loan_end_date (loan_end_date);

