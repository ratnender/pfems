-- V1__Initial_Schema.sql
-- Personal Finance & Expense Management System - Initial Database Schema
-- MySQL 8.0+ Compatible

-- Users Table (Authentication & Tenant Root)
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_users_email (email),
    KEY idx_users_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- User Profiles Table (SELF/SPOUSE Multi-Tenant)
CREATE TABLE user_profiles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    profile_type VARCHAR(20) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    pan_number VARCHAR(10) UNIQUE,
    aadhar_number VARCHAR(12),
    date_of_birth DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    UNIQUE KEY uk_user_profile_type (user_id, profile_type),
    KEY idx_user_profiles_user_id (user_id),
    CONSTRAINT fk_user_profiles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Accounts Table (Bank Accounts, Wallets, etc.)
CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    account_number VARCHAR(50),
    account_type VARCHAR(30) NOT NULL,
    bank_name VARCHAR(100),
    ifsc_code VARCHAR(11),
    current_balance DECIMAL(15, 2) DEFAULT 0.00,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_accounts_profile_id (profile_id),
    KEY idx_accounts_type (account_type),
    CONSTRAINT fk_accounts_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Income Records Table
CREATE TABLE income_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_id BIGINT NULL,
    income_type VARCHAR(30) NOT NULL,
    gross_amount DECIMAL(15, 2) NOT NULL,
    net_amount DECIMAL(15, 2) NOT NULL,
    pf_employee DECIMAL(15, 2) DEFAULT 0.00,
    pf_employer DECIMAL(15, 2) DEFAULT 0.00,
    tax_deducted DECIMAL(15, 2) DEFAULT 0.00,
    other_deductions DECIMAL(15, 2) DEFAULT 0.00,
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_income_profile_id (profile_id),
    KEY idx_income_transaction_date (transaction_date),
    KEY idx_income_type (income_type),
    CONSTRAINT fk_income_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_income_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Investments Table (RD, FD, Stocks)
CREATE TABLE investments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_id BIGINT NULL,
    investment_type VARCHAR(20) NOT NULL,
    investment_name VARCHAR(100) NOT NULL,
    principal_amount DECIMAL(15, 2) NOT NULL,
    current_value DECIMAL(15, 2),
    interest_rate DECIMAL(5, 2),
    start_date DATE NOT NULL,
    maturity_date DATE,
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    institution_name VARCHAR(100),
    certificate_number VARCHAR(50),
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_investments_profile_id (profile_id),
    KEY idx_investments_type (investment_type),
    KEY idx_investments_status (status),
    KEY idx_investments_maturity_date (maturity_date),
    CONSTRAINT fk_investments_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_investments_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Stock Transactions Table (Buy/Sell/Dividend)
CREATE TABLE stock_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    investment_id BIGINT NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    quantity DECIMAL(15, 4),
    price_per_unit DECIMAL(15, 2),
    total_amount DECIMAL(15, 2) NOT NULL,
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_stock_trans_investment_id (investment_id),
    KEY idx_stock_trans_transaction_date (transaction_date),
    CONSTRAINT fk_stock_trans_investment FOREIGN KEY (investment_id) REFERENCES investments(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tax Records Table (Form 26AS, ITR)
CREATE TABLE tax_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    assessment_year VARCHAR(10) NOT NULL,
    form_26as_total DECIMAL(15, 2),
    itr_filed BOOLEAN DEFAULT FALSE,
    itr_filing_date DATE,
    itr_acknowledgment_number VARCHAR(50),
    refund_amount DECIMAL(15, 2),
    refund_received_date DATE,
    tax_liability DECIMAL(15, 2),
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    UNIQUE KEY uk_tax_profile_fy (profile_id, financial_year),
    KEY idx_tax_profile_id (profile_id),
    KEY idx_tax_financial_year (financial_year),
    CONSTRAINT fk_tax_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Expenses Table
CREATE TABLE expenses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_id BIGINT NULL,
    category VARCHAR(30) NOT NULL,
    sub_category VARCHAR(50),
    expense_name VARCHAR(100) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    is_recurring BOOLEAN DEFAULT FALSE,
    recurrence_pattern VARCHAR(20),
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_expenses_profile_id (profile_id),
    KEY idx_expenses_category (category),
    KEY idx_expenses_transaction_date (transaction_date),
    KEY idx_expenses_recurring (is_recurring),
    CONSTRAINT fk_expenses_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_expenses_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insurance Policies Table
CREATE TABLE insurance_policies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    policy_type VARCHAR(30) NOT NULL,
    policy_number VARCHAR(50) UNIQUE NOT NULL,
    provider_name VARCHAR(100) NOT NULL,
    premium_amount DECIMAL(15, 2) NOT NULL,
    sum_assured DECIMAL(15, 2),
    start_date DATE NOT NULL,
    end_date DATE,
    premium_frequency VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_insurance_profile_id (profile_id),
    KEY idx_insurance_type (policy_type),
    CONSTRAINT fk_insurance_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- EMI Records Table
CREATE TABLE emi_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_id BIGINT NULL,
    emi_type VARCHAR(30) NOT NULL,
    principal_amount DECIMAL(15, 2) NOT NULL,
    interest_rate DECIMAL(5, 2) NOT NULL,
    emi_amount DECIMAL(15, 2) NOT NULL,
    tenure_months INT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    outstanding_amount DECIMAL(15, 2) NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    lender_name VARCHAR(100),
    loan_account_number VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted_at TIMESTAMP NULL,
    KEY idx_emi_profile_id (profile_id),
    KEY idx_emi_type (emi_type),
    KEY idx_emi_active (is_active),
    CONSTRAINT fk_emi_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_emi_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Unified Transaction Ledger (Immutable Audit Trail)
CREATE TABLE transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    account_id BIGINT NULL,
    transaction_type VARCHAR(30) NOT NULL,
    reference_type VARCHAR(30) NOT NULL,
    reference_id BIGINT NOT NULL,
    debit_amount DECIMAL(15, 2) DEFAULT 0.00,
    credit_amount DECIMAL(15, 2) DEFAULT 0.00,
    transaction_date DATE NOT NULL,
    entry_date DATE NULL,
    description LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_transactions_profile_id (profile_id),
    KEY idx_transactions_account_id (account_id),
    KEY idx_transactions_transaction_date (transaction_date),
    KEY idx_transactions_reference (reference_type, reference_id),
    CONSTRAINT fk_transactions_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE,
    CONSTRAINT fk_transactions_account FOREIGN KEY (account_id) REFERENCES accounts(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Scheduler Audit Table (Zero-Loss Job Tracking)
CREATE TABLE scheduler_audit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_name VARCHAR(100) NOT NULL,
    scheduled_time TIMESTAMP NOT NULL,
    execution_time TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL,
    execution_duration_ms BIGINT,
    error_message LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_scheduler_audit_job_name (job_name),
    KEY idx_scheduler_audit_scheduled_time (scheduled_time),
    KEY idx_scheduler_audit_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Email Log Table (Delta Detection & Retry)
CREATE TABLE email_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recipient_email VARCHAR(100) NOT NULL,
    profile_id BIGINT NULL,
    subject VARCHAR(255) NOT NULL,
    email_type VARCHAR(50) NOT NULL,
    report_period VARCHAR(20),
    content_hash VARCHAR(64) NOT NULL,
    sent_at TIMESTAMP NULL,
    status VARCHAR(20) NOT NULL,
    retry_count INT DEFAULT 0,
    last_retry_at TIMESTAMP NULL,
    error_message LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_email_logs_profile_id (profile_id),
    KEY idx_email_logs_status (status),
    KEY idx_email_logs_type_period (email_type, report_period),
    CONSTRAINT fk_email_logs_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ShedLock Table (Distributed Lock Management)
CREATE TABLE shedlock (
    name VARCHAR(64) NOT NULL PRIMARY KEY,
    lock_until TIMESTAMP NOT NULL,
    locked_at TIMESTAMP NOT NULL,
    locked_by VARCHAR(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Recalculation Queue Table (Track Retroactive Changes)
CREATE TABLE recalculation_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    entity_type VARCHAR(30) NOT NULL,
    entity_id BIGINT NOT NULL,
    original_transaction_date DATE,
    new_transaction_date DATE,
    status VARCHAR(20) DEFAULT 'PENDING',
    processed_at TIMESTAMP NULL,
    error_message LONGTEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_recalc_queue_status (status),
    KEY idx_recalc_queue_profile_id (profile_id),
    CONSTRAINT fk_recalc_queue_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
