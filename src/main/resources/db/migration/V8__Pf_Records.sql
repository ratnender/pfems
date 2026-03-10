-- V8__Pf_Records.sql
-- Monthly PF contribution tracking with passbook submission status

CREATE TABLE pf_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    profile_id BIGINT NOT NULL,
    year INT NOT NULL,
    month TINYINT NOT NULL COMMENT '1=Jan, 12=Dec',
    employee_contribution DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    employer_contribution DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    vpf_contribution DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    total_contribution DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    submitted_to_passbook BOOLEAN NOT NULL DEFAULT FALSE,
    submission_date DATE NULL,
    uan_number VARCHAR(20) NULL,
    description TEXT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NULL ON UPDATE CURRENT_TIMESTAMP,
    deleted_at DATETIME NULL,
    CONSTRAINT fk_pf_record_profile FOREIGN KEY (profile_id) REFERENCES user_profiles(id),
    UNIQUE KEY uk_pf_record_profile_year_month (profile_id, year, month)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

ALTER TABLE pf_records
    ADD KEY idx_pf_record_year (year),
    ADD KEY idx_pf_record_submitted (submitted_to_passbook);

