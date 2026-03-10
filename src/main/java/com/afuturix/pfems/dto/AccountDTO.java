package com.afuturix.pfems.dto;

import com.afuturix.pfems.entity.Account;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create or update a financial account (supports Salary, Savings, PPF, FD, RD, Credit Card, Loans, etc.)")
public class AccountDTO {

    @Schema(description = "Account ID (for update operations)", example = "1")
    private Long id;

    @NotNull(message = "Profile ID is required")
    @Schema(description = "User profile ID this account belongs to", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long profileId;

    @NotBlank(message = "Account name is required")
    @Size(max = 100, message = "Account name cannot exceed 100 characters")
    @Schema(description = "Display name for the account", example = "HDFC Car Loan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String accountName;

    @Size(max = 50, message = "Account number cannot exceed 50 characters")
    @Schema(description = "Bank/Card/Loan account number", example = "LNHDF0012345678")
    private String accountNumber;

    @NotNull(message = "Account type is required")
    @Schema(description = "Type of account", example = "LOAN",
            allowableValues = {"SALARY", "SAVINGS", "CURRENT", "PF", "PPF", "FD", "RD", "NPS", "DEMAT", "WALLET", "CREDIT_CARD", "LOAN", "INVESTMENT", "OTHER"},
            requiredMode = Schema.RequiredMode.REQUIRED)
    private Account.AccountType accountType;

    @Size(max = 100, message = "Bank name cannot exceed 100 characters")
    @Schema(description = "Name of the bank/institution", example = "HDFC Bank")
    private String bankName;

    @Size(max = 100, message = "Branch name cannot exceed 100 characters")
    @Schema(description = "Branch name", example = "Connaught Place, New Delhi")
    private String branchName;

    @Size(max = 11, message = "IFSC code cannot exceed 11 characters")
    @Pattern(regexp = "^$|^[A-Z]{4}0[A-Z0-9]{6}$", message = "Invalid IFSC code format (e.g., HDFC0001234)")
    @Schema(description = "IFSC code of the bank branch", example = "HDFC0001234")
    private String ifscCode;

    @DecimalMin(value = "0.0", message = "Current balance must be non-negative")
    @Schema(description = "Current balance in the account", example = "150000.00")
    private BigDecimal currentBalance;

    @DecimalMin(value = "0.0", message = "Interest rate must be non-negative")
    @DecimalMax(value = "100.0", message = "Interest rate cannot exceed 100%")
    @Schema(description = "Annual interest rate (applicable for FD/RD/PPF/Savings/Loans)", example = "8.75")
    private BigDecimal interestRate;

    @Schema(description = "Credit limit (applicable for Credit Card)", example = "200000.00")
    private BigDecimal creditLimit;

    @Schema(description = "Date the account was opened", example = "2024-01-15")
    private LocalDate openingDate;

    @Schema(description = "Maturity date (applicable for FD/RD/PPF)", example = "2029-01-15")
    private LocalDate maturityDate;

    @Size(max = 100, message = "Nominee name cannot exceed 100 characters")
    @Schema(description = "Nominee name for the account", example = "Aarti Gupta")
    private String nomineeName;

    @Size(max = 1000, message = "Notes cannot exceed 1000 characters")
    @Schema(description = "Additional notes/remarks about the account", example = "Car: Hyundai Creta 2024 SX(O)")
    private String notes;

    // ─── Loan-Specific Fields (required when accountType = LOAN) ─────────

    @Schema(description = "Type of loan (required when accountType is LOAN)", example = "AUTO_LOAN",
            allowableValues = {"AUTO_LOAN", "HOME_LOAN", "PERSONAL_LOAN", "EDUCATION_LOAN", "GOLD_LOAN",
                    "BUSINESS_LOAN", "LOAN_AGAINST_PROPERTY", "LOAN_AGAINST_FD", "CREDIT_CARD_LOAN", "TWO_WHEELER_LOAN", "OTHER"})
    private Account.LoanType loanType;

    @Size(max = 100, message = "Lender name cannot exceed 100 characters")
    @Schema(description = "Name of the lender/finance company", example = "HDFC Bank Auto Loans")
    private String lenderName;

    @DecimalMin(value = "0.01", message = "Loan amount must be positive")
    @Schema(description = "Original sanctioned loan amount", example = "800000.00")
    private BigDecimal loanAmount;

    @DecimalMin(value = "0.0", message = "Outstanding balance must be non-negative")
    @Schema(description = "Current outstanding/remaining principal balance", example = "542000.00")
    private BigDecimal outstandingBalance;

    @DecimalMin(value = "0.01", message = "EMI amount must be positive")
    @Schema(description = "Current monthly EMI amount", example = "16520.00")
    private BigDecimal emiAmount;

    @Schema(description = "Loan disbursement/start date", example = "2024-03-10")
    private LocalDate loanStartDate;

    @Schema(description = "Loan end date (last EMI date)", example = "2029-03-10")
    private LocalDate loanEndDate;

    @Schema(description = "Next EMI payment due date", example = "2026-04-05")
    private LocalDate nextEmiDueDate;

    @Min(value = 1, message = "Loan term must be at least 1 month")
    @Max(value = 600, message = "Loan term cannot exceed 600 months")
    @Schema(description = "Original loan tenure in months", example = "60")
    private Integer loanTermMonths;

    @Min(value = 0, message = "Balance tenure cannot be negative")
    @Schema(description = "Remaining tenure in months", example = "36")
    private Integer balanceTenureMonths;

    @Min(value = 1, message = "EMI day must be between 1 and 28")
    @Max(value = 28, message = "EMI day must be between 1 and 28")
    @Schema(description = "Day of month EMI is deducted (1-28)", example = "5")
    private Integer emiDayOfMonth;

    @DecimalMin(value = "0.0", message = "Processing fee must be non-negative")
    @Schema(description = "Loan processing/origination fee", example = "8000.00")
    private BigDecimal processingFee;

    @DecimalMin(value = "0.0", message = "Foreclosure charges must be non-negative")
    @DecimalMax(value = "100.0", message = "Foreclosure charges cannot exceed 100%")
    @Schema(description = "Foreclosure/prepayment penalty percentage", example = "2.50")
    private BigDecimal foreclosureCharges;

    // ─── Credit Card-Specific Fields (when accountType = CREDIT_CARD) ────

    @Schema(description = "Card network/issuer", example = "VISA",
            allowableValues = {"VISA", "MASTERCARD", "RUPAY", "AMEX", "DINERS_CLUB", "DISCOVER", "OTHER"})
    private Account.CardNetwork cardNetwork;

    @Size(max = 4, message = "Card last four digits must be exactly 4 characters")
    @Pattern(regexp = "^$|^\\d{4}$", message = "Card last four digits must be exactly 4 numeric digits")
    @Schema(description = "Last 4 digits of the card number", example = "7890")
    private String cardLastFourDigits;

    @Schema(description = "Card expiry date (month/year)", example = "2029-06-30")
    private LocalDate cardExpiryDate;

    @DecimalMin(value = "0.0", message = "Outstanding amount must be non-negative")
    @Schema(description = "Current outstanding/unbilled + billed amount on card", example = "45200.00")
    private BigDecimal outstandingAmount;

    @DecimalMin(value = "0.0", message = "Total due amount must be non-negative")
    @Schema(description = "Total due amount for current billing cycle", example = "32500.00")
    private BigDecimal totalDueAmount;

    @DecimalMin(value = "0.0", message = "Minimum due must be non-negative")
    @Schema(description = "Minimum amount due for current billing cycle", example = "1625.00")
    private BigDecimal minimumDueAmount;

    @DecimalMin(value = "0.0", message = "Available credit limit must be non-negative")
    @Schema(description = "Remaining available credit limit", example = "154800.00")
    private BigDecimal availableCreditLimit;

    @Min(value = 1, message = "Billing cycle day must be between 1 and 28")
    @Max(value = 28, message = "Billing cycle day must be between 1 and 28")
    @Schema(description = "Day of month when billing cycle closes (1-28)", example = "15")
    private Integer billingCycleDay;

    @Min(value = 1, message = "Payment due day must be between 1 and 28")
    @Max(value = 28, message = "Payment due day must be between 1 and 28")
    @Schema(description = "Day of month when payment is due (1-28)", example = "5")
    private Integer paymentDueDay;

    @Schema(description = "Next payment due date", example = "2026-04-05")
    private LocalDate nextPaymentDueDate;

    @DecimalMin(value = "0.0", message = "Annual fee must be non-negative")
    @Schema(description = "Annual/Renewal fee for the card", example = "499.00")
    private BigDecimal annualFee;

    @Min(value = 0, message = "Reward points cannot be negative")
    @Schema(description = "Current accumulated reward points", example = "12450")
    private Long rewardPoints;

    @Size(max = 100, message = "Card holder name cannot exceed 100 characters")
    @Schema(description = "Name printed on the card", example = "RATNENDER GUPTA")
    private String cardHolderName;

    // ─── Salary-Specific Fields (when accountType = SALARY) ──────────────

    @DecimalMin(value = "0.0", message = "Total CTC must be non-negative")
    @Schema(description = "Annual Cost to Company (CTC)", example = "1800000.00")
    private BigDecimal totalCtc;

    @DecimalMin(value = "0.0", message = "Basic salary must be non-negative")
    @Schema(description = "Monthly basic salary component", example = "75000.00")
    private BigDecimal basicSalary;

    @DecimalMin(value = "0.0", message = "HRA must be non-negative")
    @Schema(description = "Monthly House Rent Allowance", example = "30000.00")
    private BigDecimal hra;

    @DecimalMin(value = "0.0", message = "LTA must be non-negative")
    @Schema(description = "Leave Travel Allowance (annual, part of CTC)", example = "50000.00")
    private BigDecimal lta;

    @DecimalMin(value = "0.0", message = "Other allowance must be non-negative")
    @Schema(description = "Other monthly allowances (special, conveyance, medical, etc.)", example = "15000.00")
    private BigDecimal otherAllowance;

    @DecimalMin(value = "0.0", message = "Variable bonus must be non-negative")
    @Schema(description = "Annual variable/performance bonus as part of CTC", example = "200000.00")
    private BigDecimal variableBonus;

    @DecimalMin(value = "0.0", message = "Additional bonus must be non-negative")
    @Schema(description = "Additional bonus outside CTC (joining/retention/spot)", example = "50000.00")
    private BigDecimal additionalBonus;

    @DecimalMin(value = "0.0", message = "Monthly PF deduction must be non-negative")
    @Schema(description = "Monthly PF deduction from salary", example = "1800.00")
    private BigDecimal monthlyPfDeduction;

    @DecimalMin(value = "0.0", message = "Monthly tax deduction must be non-negative")
    @Schema(description = "Monthly TDS deducted from salary", example = "15000.00")
    private BigDecimal monthlyTaxDeduction;

    @Size(max = 150, message = "Employer name cannot exceed 150 characters")
    @Schema(description = "Name of the employer/company", example = "Infosys Limited")
    private String employerName;

    // ─── PF/PPF-Specific Fields ──────────────────────────────────────────

    @Size(max = 20, message = "UAN number cannot exceed 20 characters")
    @Schema(description = "Universal Account Number (for PF accounts)", example = "101234567890")
    private String uanNumber;

    @Size(max = 30, message = "PF account number cannot exceed 30 characters")
    @Schema(description = "PF/PPF account number", example = "MH/BOM/12345/000/0012345")
    private String pfAccountNumber;

    @Schema(description = "Linked bank (salary/savings) account ID for PF contributions", example = "1")
    private Long linkedBankAccountId;

    // ─── Balance Tracking ────────────────────────────────────────────────

    @Schema(description = "Date the current balance was last verified/updated", example = "2026-03-10")
    private LocalDate balanceAsOfDate;
}

