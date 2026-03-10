package com.afuturix.pfems.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
    private UserProfile profile;

    @Column(name = "account_name", nullable = false, length = 100)
    private String accountName;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "account_type", nullable = false, length = 30)
    private AccountType accountType;

    @Column(name = "bank_name", length = 100)
    private String bankName;

    @Column(name = "branch_name", length = 100)
    private String branchName;

    @Column(name = "ifsc_code", length = 11)
    private String ifscCode;

    @Column(name = "current_balance", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal currentBalance = BigDecimal.ZERO;

    @Column(name = "interest_rate", precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Column(name = "credit_limit", precision = 15, scale = 2)
    private BigDecimal creditLimit;

    @Column(name = "opening_date")
    private LocalDate openingDate;

    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    @Column(name = "nominee_name", length = 100)
    private String nomineeName;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    // ─── Loan-Specific Fields ────────────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "loan_type", length = 30)
    private LoanType loanType;

    @Column(name = "lender_name", length = 100)
    private String lenderName;

    @Column(name = "loan_amount", precision = 15, scale = 2)
    private BigDecimal loanAmount;

    @Column(name = "outstanding_balance", precision = 15, scale = 2)
    private BigDecimal outstandingBalance;

    @Column(name = "emi_amount", precision = 15, scale = 2)
    private BigDecimal emiAmount;

    @Column(name = "loan_start_date")
    private LocalDate loanStartDate;

    @Column(name = "loan_end_date")
    private LocalDate loanEndDate;

    @Column(name = "next_emi_due_date")
    private LocalDate nextEmiDueDate;

    @Column(name = "loan_term_months")
    private Integer loanTermMonths;

    @Column(name = "balance_tenure_months")
    private Integer balanceTenureMonths;

    @Column(name = "emi_day_of_month")
    private Integer emiDayOfMonth;

    @Column(name = "processing_fee", precision = 15, scale = 2)
    private BigDecimal processingFee;

    @Column(name = "foreclosure_charges", precision = 5, scale = 2)
    private BigDecimal foreclosureCharges;

    // ─── Credit Card-Specific Fields ─────────────────────────────────────

    @Enumerated(EnumType.STRING)
    @Column(name = "card_network", length = 20)
    private CardNetwork cardNetwork;

    @Column(name = "card_last_four_digits", length = 4)
    private String cardLastFourDigits;

    @Column(name = "card_expiry_date")
    private LocalDate cardExpiryDate;

    @Column(name = "outstanding_amount", precision = 15, scale = 2)
    private BigDecimal outstandingAmount;

    @Column(name = "total_due_amount", precision = 15, scale = 2)
    private BigDecimal totalDueAmount;

    @Column(name = "minimum_due_amount", precision = 15, scale = 2)
    private BigDecimal minimumDueAmount;

    @Column(name = "available_credit_limit", precision = 15, scale = 2)
    private BigDecimal availableCreditLimit;

    @Column(name = "billing_cycle_day")
    private Integer billingCycleDay;

    @Column(name = "payment_due_day")
    private Integer paymentDueDay;

    @Column(name = "next_payment_due_date")
    private LocalDate nextPaymentDueDate;

    @Column(name = "annual_fee", precision = 15, scale = 2)
    private BigDecimal annualFee;

    @Column(name = "reward_points")
    private Long rewardPoints;

    @Column(name = "card_holder_name", length = 100)
    private String cardHolderName;

    // ─── Salary-Specific Fields ──────────────────────────────────────────

    @Column(name = "total_ctc", precision = 15, scale = 2)
    private BigDecimal totalCtc;

    @Column(name = "basic_salary", precision = 15, scale = 2)
    private BigDecimal basicSalary;

    @Column(name = "hra", precision = 15, scale = 2)
    private BigDecimal hra;

    @Column(name = "lta", precision = 15, scale = 2)
    private BigDecimal lta;

    @Column(name = "other_allowance", precision = 15, scale = 2)
    private BigDecimal otherAllowance;

    @Column(name = "variable_bonus", precision = 15, scale = 2)
    private BigDecimal variableBonus;

    @Column(name = "additional_bonus", precision = 15, scale = 2)
    private BigDecimal additionalBonus;

    @Column(name = "monthly_pf_deduction", precision = 15, scale = 2)
    private BigDecimal monthlyPfDeduction;

    @Column(name = "monthly_tax_deduction", precision = 15, scale = 2)
    private BigDecimal monthlyTaxDeduction;

    @Column(name = "employer_name", length = 150)
    private String employerName;

    // ─── PF/PPF-Specific Fields ──────────────────────────────────────────

    @Column(name = "uan_number", length = 20)
    private String uanNumber;

    @Column(name = "pf_account_number", length = 30)
    private String pfAccountNumber;

    @Column(name = "linked_bank_account_id")
    private Long linkedBankAccountId;

    // ─── Balance Tracking ────────────────────────────────────────────────

    @Column(name = "balance_as_of_date")
    private LocalDate balanceAsOfDate;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
        this.isActive = false;
    }

    public boolean isLoanAccount() {
        return accountType == AccountType.LOAN;
    }

    public boolean isCreditCardAccount() {
        return accountType == AccountType.CREDIT_CARD;
    }

    public boolean isSalaryAccount() {
        return accountType == AccountType.SALARY;
    }

    public boolean isPfAccount() {
        return accountType == AccountType.PF;
    }

    public boolean isPpfAccount() {
        return accountType == AccountType.PPF;
    }

    public enum AccountType {
        SALARY,
        SAVINGS,
        CURRENT,
        PF,
        PPF,
        FD,
        RD,
        NPS,
        DEMAT,
        WALLET,
        CREDIT_CARD,
        LOAN,
        INVESTMENT,
        OTHER
    }

    public enum LoanType {
        AUTO_LOAN,
        HOME_LOAN,
        PERSONAL_LOAN,
        EDUCATION_LOAN,
        GOLD_LOAN,
        BUSINESS_LOAN,
        LOAN_AGAINST_PROPERTY,
        LOAN_AGAINST_FD,
        CREDIT_CARD_LOAN,
        TWO_WHEELER_LOAN,
        OTHER
    }

    public enum CardNetwork {
        VISA,
        MASTERCARD,
        RUPAY,
        AMEX,
        DINERS_CLUB,
        DISCOVER,
        OTHER
    }
}

