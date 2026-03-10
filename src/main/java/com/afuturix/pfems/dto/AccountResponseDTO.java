package com.afuturix.pfems.dto;

import com.afuturix.pfems.entity.Account;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Account details response")
public class AccountResponseDTO {

    @Schema(description = "Account ID")
    private Long id;

    @Schema(description = "Profile ID")
    private Long profileId;

    @Schema(description = "Profile name")
    private String profileName;

    @Schema(description = "Display name of the account")
    private String accountName;

    @Schema(description = "Account number")
    private String accountNumber;

    @Schema(description = "Account type")
    private Account.AccountType accountType;

    @Schema(description = "Account type display label")
    private String accountTypeLabel;

    @Schema(description = "Bank/Institution name")
    private String bankName;

    @Schema(description = "Branch name")
    private String branchName;

    @Schema(description = "IFSC code")
    private String ifscCode;

    @Schema(description = "Current balance")
    private BigDecimal currentBalance;

    @Schema(description = "Annual interest rate")
    private BigDecimal interestRate;

    @Schema(description = "Credit limit (for credit cards)")
    private BigDecimal creditLimit;

    @Schema(description = "Account opening date")
    private LocalDate openingDate;

    @Schema(description = "Maturity date (for FD/RD/PPF)")
    private LocalDate maturityDate;

    @Schema(description = "Nominee name")
    private String nomineeName;

    @Schema(description = "Additional notes")
    private String notes;

    // ─── Loan-Specific Response Fields ───────────────────────────────────

    @Schema(description = "Type of loan (AUTO_LOAN, HOME_LOAN, etc.)")
    private Account.LoanType loanType;

    @Schema(description = "Loan type display label")
    private String loanTypeLabel;

    @Schema(description = "Lender/finance company name")
    private String lenderName;

    @Schema(description = "Original sanctioned loan amount")
    private BigDecimal loanAmount;

    @Schema(description = "Current outstanding principal balance")
    private BigDecimal outstandingBalance;

    @Schema(description = "Monthly EMI amount")
    private BigDecimal emiAmount;

    @Schema(description = "Loan start/disbursement date")
    private LocalDate loanStartDate;

    @Schema(description = "Loan end date (last EMI)")
    private LocalDate loanEndDate;

    @Schema(description = "Next EMI payment due date")
    private LocalDate nextEmiDueDate;

    @Schema(description = "Original loan tenure in months")
    private Integer loanTermMonths;

    @Schema(description = "Remaining tenure in months")
    private Integer balanceTenureMonths;

    @Schema(description = "Day of month EMI is deducted")
    private Integer emiDayOfMonth;

    @Schema(description = "Loan processing fee")
    private BigDecimal processingFee;

    @Schema(description = "Foreclosure/prepayment penalty percentage")
    private BigDecimal foreclosureCharges;

    // ─── Credit Card-Specific Response Fields ────────────────────────────

    @Schema(description = "Card network (VISA, MASTERCARD, RUPAY, etc.)")
    private Account.CardNetwork cardNetwork;

    @Schema(description = "Card network display label")
    private String cardNetworkLabel;

    @Schema(description = "Last 4 digits of card number")
    private String cardLastFourDigits;

    @Schema(description = "Card expiry date")
    private LocalDate cardExpiryDate;

    @Schema(description = "Current outstanding amount on card")
    private BigDecimal outstandingAmount;

    @Schema(description = "Total due for current billing cycle")
    private BigDecimal totalDueAmount;

    @Schema(description = "Minimum due for current billing cycle")
    private BigDecimal minimumDueAmount;

    @Schema(description = "Available remaining credit limit")
    private BigDecimal availableCreditLimit;

    @Schema(description = "Billing cycle closing day of month")
    private Integer billingCycleDay;

    @Schema(description = "Payment due day of month")
    private Integer paymentDueDay;

    @Schema(description = "Next payment due date")
    private LocalDate nextPaymentDueDate;

    @Schema(description = "Annual/Renewal fee")
    private BigDecimal annualFee;

    @Schema(description = "Accumulated reward points")
    private Long rewardPoints;

    @Schema(description = "Name printed on card")
    private String cardHolderName;

    // ─── Salary-Specific Response Fields ─────────────────────────────────

    @Schema(description = "Annual Cost to Company (CTC)")
    private BigDecimal totalCtc;

    @Schema(description = "Monthly basic salary")
    private BigDecimal basicSalary;

    @Schema(description = "Monthly HRA")
    private BigDecimal hra;

    @Schema(description = "Annual LTA (part of CTC)")
    private BigDecimal lta;

    @Schema(description = "Other monthly allowances")
    private BigDecimal otherAllowance;

    @Schema(description = "Annual variable bonus (part of CTC)")
    private BigDecimal variableBonus;

    @Schema(description = "Additional bonus (outside CTC)")
    private BigDecimal additionalBonus;

    @Schema(description = "Monthly PF deduction")
    private BigDecimal monthlyPfDeduction;

    @Schema(description = "Monthly TDS deduction")
    private BigDecimal monthlyTaxDeduction;

    @Schema(description = "Employer/company name")
    private String employerName;

    // ─── PF/PPF-Specific Response Fields ─────────────────────────────────

    @Schema(description = "Universal Account Number")
    private String uanNumber;

    @Schema(description = "PF/PPF account number")
    private String pfAccountNumber;

    @Schema(description = "Linked bank account ID for PF")
    private Long linkedBankAccountId;

    @Schema(description = "Linked bank account name for PF")
    private String linkedBankAccountName;

    // ─── Balance Tracking ────────────────────────────────────────────────

    @Schema(description = "Date when balance was last verified")
    private LocalDate balanceAsOfDate;

    // ─── Common Fields ───────────────────────────────────────────────────

    @Schema(description = "Whether the account is active")
    private Boolean isActive;

    @Schema(description = "Account creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last updated timestamp")
    private LocalDateTime updatedAt;

    /**
     * Converts an Account entity to a response DTO.
     */
    public static AccountResponseDTO fromEntity(Account account) {
        AccountResponseDTOBuilder builder = AccountResponseDTO.builder()
                .id(account.getId())
                .profileId(account.getProfile().getId())
                .profileName(account.getProfile().getFullName())
                .accountName(account.getAccountName())
                .accountNumber(account.getAccountNumber())
                .accountType(account.getAccountType())
                .accountTypeLabel(getAccountTypeLabel(account.getAccountType()))
                .bankName(account.getBankName())
                .branchName(account.getBranchName())
                .ifscCode(account.getIfscCode())
                .currentBalance(account.getCurrentBalance())
                .interestRate(account.getInterestRate())
                .creditLimit(account.getCreditLimit())
                .openingDate(account.getOpeningDate())
                .maturityDate(account.getMaturityDate())
                .nomineeName(account.getNomineeName())
                .notes(account.getNotes())
                .isActive(account.getIsActive())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt());

        // Populate loan fields only for LOAN accounts
        if (account.isLoanAccount()) {
            builder.loanType(account.getLoanType())
                    .loanTypeLabel(getLoanTypeLabel(account.getLoanType()))
                    .lenderName(account.getLenderName())
                    .loanAmount(account.getLoanAmount())
                    .outstandingBalance(account.getOutstandingBalance())
                    .emiAmount(account.getEmiAmount())
                    .loanStartDate(account.getLoanStartDate())
                    .loanEndDate(account.getLoanEndDate())
                    .nextEmiDueDate(account.getNextEmiDueDate())
                    .loanTermMonths(account.getLoanTermMonths())
                    .balanceTenureMonths(account.getBalanceTenureMonths())
                    .emiDayOfMonth(account.getEmiDayOfMonth())
                    .processingFee(account.getProcessingFee())
                    .foreclosureCharges(account.getForeclosureCharges());
        }

        // Populate credit card fields only for CREDIT_CARD accounts
        if (account.isCreditCardAccount()) {
            builder.cardNetwork(account.getCardNetwork())
                    .cardNetworkLabel(getCardNetworkLabel(account.getCardNetwork()))
                    .cardLastFourDigits(account.getCardLastFourDigits())
                    .cardExpiryDate(account.getCardExpiryDate())
                    .outstandingAmount(account.getOutstandingAmount())
                    .totalDueAmount(account.getTotalDueAmount())
                    .minimumDueAmount(account.getMinimumDueAmount())
                    .availableCreditLimit(account.getAvailableCreditLimit())
                    .billingCycleDay(account.getBillingCycleDay())
                    .paymentDueDay(account.getPaymentDueDay())
                    .nextPaymentDueDate(account.getNextPaymentDueDate())
                    .annualFee(account.getAnnualFee())
                    .rewardPoints(account.getRewardPoints())
                    .cardHolderName(account.getCardHolderName());
        }

        // Populate salary fields only for SALARY accounts
        if (account.isSalaryAccount()) {
            builder.totalCtc(account.getTotalCtc())
                    .basicSalary(account.getBasicSalary())
                    .hra(account.getHra())
                    .lta(account.getLta())
                    .otherAllowance(account.getOtherAllowance())
                    .variableBonus(account.getVariableBonus())
                    .additionalBonus(account.getAdditionalBonus())
                    .monthlyPfDeduction(account.getMonthlyPfDeduction())
                    .monthlyTaxDeduction(account.getMonthlyTaxDeduction())
                    .employerName(account.getEmployerName());
        }

        // Populate PF/PPF fields
        if (account.isPfAccount() || account.isPpfAccount()) {
            builder.uanNumber(account.getUanNumber())
                    .pfAccountNumber(account.getPfAccountNumber())
                    .linkedBankAccountId(account.getLinkedBankAccountId())
                    .employerName(account.getEmployerName());
        }

        // Balance tracking
        builder.balanceAsOfDate(account.getBalanceAsOfDate());

        return builder.build();
    }

    private static String getAccountTypeLabel(Account.AccountType type) {
        return switch (type) {
            case SALARY -> "Salary Account";
            case SAVINGS -> "Savings Account";
            case CURRENT -> "Current Account";
            case PF -> "Provident Fund (PF)";
            case PPF -> "Public Provident Fund (PPF)";
            case FD -> "Fixed Deposit (FD)";
            case RD -> "Recurring Deposit (RD)";
            case NPS -> "National Pension Scheme (NPS)";
            case DEMAT -> "Demat Account";
            case WALLET -> "Digital Wallet";
            case CREDIT_CARD -> "Credit Card";
            case LOAN -> "Loan Account";
            case INVESTMENT -> "Investment Account";
            case OTHER -> "Other";
        };
    }

    private static String getLoanTypeLabel(Account.LoanType loanType) {
        if (loanType == null) return null;
        return switch (loanType) {
            case AUTO_LOAN -> "Auto / Car Loan";
            case HOME_LOAN -> "Home Loan / Mortgage";
            case PERSONAL_LOAN -> "Personal Loan";
            case EDUCATION_LOAN -> "Education Loan";
            case GOLD_LOAN -> "Gold Loan";
            case BUSINESS_LOAN -> "Business Loan";
            case LOAN_AGAINST_PROPERTY -> "Loan Against Property (LAP)";
            case LOAN_AGAINST_FD -> "Loan Against Fixed Deposit";
            case CREDIT_CARD_LOAN -> "Credit Card Loan / EMI Conversion";
            case TWO_WHEELER_LOAN -> "Two-Wheeler Loan";
            case OTHER -> "Other Loan";
        };
    }

    private static String getCardNetworkLabel(Account.CardNetwork cardNetwork) {
        if (cardNetwork == null) return null;
        return switch (cardNetwork) {
            case VISA -> "Visa";
            case MASTERCARD -> "Mastercard";
            case RUPAY -> "RuPay";
            case AMEX -> "American Express";
            case DINERS_CLUB -> "Diners Club";
            case DISCOVER -> "Discover";
            case OTHER -> "Other";
        };
    }
}

