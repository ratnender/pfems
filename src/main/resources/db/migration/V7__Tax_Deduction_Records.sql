-- V7__Tax_Deduction_Records.sql
-- Monthly TDS tracking with 26AS submission status

CREATE TABLE tax_deduction_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    financial_year VARCHAR(10) NOT NULL COMMENT 'e.g. 2025-26',
    assessment_year VARCHAR(10) NULL COMMENT 'e.g. 2026-27',
    month TINYINT NOT NULL COMMENT '1=Jan, 12=Dec',
    quarter VARCHAR(5) NULL COMMENT 'Q1/Q2/Q3/Q4 (Indian FY)',
    tax_deducted DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    submitted_to_26as BOOLEAN NOT NULL DEFAULT FALSE,
    submission_date DATE NULL,
    tan_of_deductor VARCHAR(20) NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    CONSTRAINT fk_tax_deduction_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id),
    UNIQUE KEY uk_tax_deduction_profile_fy_month (profile_id, financial_year, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE tax_deduction_records
    ADD KEY idx_tax_deduction_fy (financial_year),
    ADD KEY idx_tax_deduction_submitted (submitted_to_26as);

