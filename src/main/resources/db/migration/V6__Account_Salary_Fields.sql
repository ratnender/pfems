-- V6__Account_Salary_Fields.sql
-- Add salary-specific fields to accounts table

ALTER TABLE accounts
    ADD COLUMN total_ctc DECIMAL(15, 2) NULL AFTER card_holder_name,
    ADD COLUMN basic_salary DECIMAL(15, 2) NULL AFTER total_ctc,
    ADD COLUMN hra DECIMAL(15, 2) NULL AFTER basic_salary,
    ADD COLUMN variable_bonus DECIMAL(15, 2) NULL AFTER hra,
    ADD COLUMN additional_bonus DECIMAL(15, 2) NULL AFTER variable_bonus,
    ADD COLUMN monthly_pf_deduction DECIMAL(15, 2) NULL AFTER additional_bonus,
    ADD COLUMN monthly_tax_deduction DECIMAL(15, 2) NULL AFTER monthly_pf_deduction,
    ADD COLUMN employer_name VARCHAR(150) NULL AFTER monthly_tax_deduction;

