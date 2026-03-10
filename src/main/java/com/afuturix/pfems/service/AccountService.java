package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.AccountDTO;
import com.afuturix.pfems.dto.AccountResponseDTO;
import com.afuturix.pfems.entity.Account;
import com.afuturix.pfems.repository.AccountRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for managing financial accounts (Salary, Savings, PPF, FD, RD, Credit Card, etc.)
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserProfileRepository userProfileRepository;

    // ─── Create ──────────────────────────────────────────────────────────

    @Transactional
    public AccountResponseDTO createAccount(AccountDTO dto) {
        log.info("Creating {} account '{}' for profile {}", dto.getAccountType(), dto.getAccountName(), dto.getProfileId());

        var profile = userProfileRepository.findById(dto.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + dto.getProfileId()));

        // Validate: no duplicate account number within same profile
        if (dto.getAccountNumber() != null && !dto.getAccountNumber().isBlank()) {
            if (accountRepository.existsByAccountNumberAndProfileId(dto.getAccountNumber(), dto.getProfileId())) {
                throw new RuntimeException("Account number '" + dto.getAccountNumber() + "' already exists for this profile");
            }
        }

        // Validate type-specific rules
        validateAccountTypeRules(dto);

        // Enforce: only 1 PF account per profile
        if (dto.getAccountType() == Account.AccountType.PF) {
            long existingPfCount = accountRepository.countByProfileIdAndAccountType(dto.getProfileId(), Account.AccountType.PF);
            if (existingPfCount > 0) {
                throw new RuntimeException("Only one Provident Fund (PF) account is allowed per profile. An active PF account already exists.");
            }
        }

        Account account = Account.builder()
                .profile(profile)
                .accountName(dto.getAccountName())
                .accountNumber(dto.getAccountNumber())
                .accountType(dto.getAccountType())
                .bankName(dto.getBankName())
                .branchName(dto.getBranchName())
                .ifscCode(dto.getIfscCode())
                .currentBalance(dto.getCurrentBalance() != null ? dto.getCurrentBalance() : BigDecimal.ZERO)
                .interestRate(dto.getInterestRate())
                .creditLimit(dto.getCreditLimit())
                .openingDate(dto.getOpeningDate())
                .maturityDate(dto.getMaturityDate())
                .nomineeName(dto.getNomineeName())
                .notes(dto.getNotes())
                // Loan-specific fields
                .loanType(dto.getLoanType())
                .lenderName(dto.getLenderName())
                .loanAmount(dto.getLoanAmount())
                .outstandingBalance(dto.getOutstandingBalance())
                .emiAmount(dto.getEmiAmount())
                .loanStartDate(dto.getLoanStartDate())
                .loanEndDate(dto.getLoanEndDate())
                .nextEmiDueDate(dto.getNextEmiDueDate())
                .loanTermMonths(dto.getLoanTermMonths())
                .balanceTenureMonths(dto.getBalanceTenureMonths())
                .emiDayOfMonth(dto.getEmiDayOfMonth())
                .processingFee(dto.getProcessingFee())
                .foreclosureCharges(dto.getForeclosureCharges())
                // Credit Card-specific fields
                .cardNetwork(dto.getCardNetwork())
                .cardLastFourDigits(dto.getCardLastFourDigits())
                .cardExpiryDate(dto.getCardExpiryDate())
                .outstandingAmount(dto.getOutstandingAmount())
                .totalDueAmount(dto.getTotalDueAmount())
                .minimumDueAmount(dto.getMinimumDueAmount())
                .availableCreditLimit(dto.getAvailableCreditLimit())
                .billingCycleDay(dto.getBillingCycleDay())
                .paymentDueDay(dto.getPaymentDueDay())
                .nextPaymentDueDate(dto.getNextPaymentDueDate())
                .annualFee(dto.getAnnualFee())
                .rewardPoints(dto.getRewardPoints())
                .cardHolderName(dto.getCardHolderName())
                // Salary-specific fields
                .totalCtc(dto.getTotalCtc())
                .basicSalary(dto.getBasicSalary())
                .hra(dto.getHra())
                .lta(dto.getLta())
                .otherAllowance(dto.getOtherAllowance())
                .variableBonus(dto.getVariableBonus())
                .additionalBonus(dto.getAdditionalBonus())
                .monthlyPfDeduction(dto.getMonthlyPfDeduction())
                .monthlyTaxDeduction(dto.getMonthlyTaxDeduction())
                .employerName(dto.getEmployerName())
                // PF/PPF-specific fields
                .uanNumber(dto.getUanNumber())
                .pfAccountNumber(dto.getPfAccountNumber())
                .linkedBankAccountId(dto.getLinkedBankAccountId())
                // Balance tracking
                .balanceAsOfDate(dto.getBalanceAsOfDate())
                .isActive(true)
                .build();

        account = accountRepository.save(account);
        log.info("Account created successfully: id={}, type={}, name={}", account.getId(), account.getAccountType(), account.getAccountName());

        return enrichResponse(AccountResponseDTO.fromEntity(account));
    }

    // ─── Update ──────────────────────────────────────────────────────────

    @Transactional
    public AccountResponseDTO updateAccount(Long id, AccountDTO dto) {
        log.info("Updating account {}", id);

        Account account = accountRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Account not found or deleted: " + id));

        // Validate type-specific rules
        validateAccountTypeRules(dto);

        account.setAccountName(dto.getAccountName());
        account.setAccountNumber(dto.getAccountNumber());
        account.setAccountType(dto.getAccountType());
        account.setBankName(dto.getBankName());
        account.setBranchName(dto.getBranchName());
        account.setIfscCode(dto.getIfscCode());
        if (dto.getCurrentBalance() != null) {
            account.setCurrentBalance(dto.getCurrentBalance());
        }
        account.setInterestRate(dto.getInterestRate());
        account.setCreditLimit(dto.getCreditLimit());
        account.setOpeningDate(dto.getOpeningDate());
        account.setMaturityDate(dto.getMaturityDate());
        account.setNomineeName(dto.getNomineeName());
        account.setNotes(dto.getNotes());

        // Loan-specific fields
        account.setLoanType(dto.getLoanType());
        account.setLenderName(dto.getLenderName());
        account.setLoanAmount(dto.getLoanAmount());
        account.setOutstandingBalance(dto.getOutstandingBalance());
        account.setEmiAmount(dto.getEmiAmount());
        account.setLoanStartDate(dto.getLoanStartDate());
        account.setLoanEndDate(dto.getLoanEndDate());
        account.setNextEmiDueDate(dto.getNextEmiDueDate());
        account.setLoanTermMonths(dto.getLoanTermMonths());
        account.setBalanceTenureMonths(dto.getBalanceTenureMonths());
        account.setEmiDayOfMonth(dto.getEmiDayOfMonth());
        account.setProcessingFee(dto.getProcessingFee());
        account.setForeclosureCharges(dto.getForeclosureCharges());

        // Credit Card-specific fields
        account.setCardNetwork(dto.getCardNetwork());
        account.setCardLastFourDigits(dto.getCardLastFourDigits());
        account.setCardExpiryDate(dto.getCardExpiryDate());
        account.setOutstandingAmount(dto.getOutstandingAmount());
        account.setTotalDueAmount(dto.getTotalDueAmount());
        account.setMinimumDueAmount(dto.getMinimumDueAmount());
        account.setAvailableCreditLimit(dto.getAvailableCreditLimit());
        account.setBillingCycleDay(dto.getBillingCycleDay());
        account.setPaymentDueDay(dto.getPaymentDueDay());
        account.setNextPaymentDueDate(dto.getNextPaymentDueDate());
        account.setAnnualFee(dto.getAnnualFee());
        account.setRewardPoints(dto.getRewardPoints());
        account.setCardHolderName(dto.getCardHolderName());

        // Salary-specific fields
        account.setTotalCtc(dto.getTotalCtc());
        account.setBasicSalary(dto.getBasicSalary());
        account.setHra(dto.getHra());
        account.setLta(dto.getLta());
        account.setOtherAllowance(dto.getOtherAllowance());
        account.setVariableBonus(dto.getVariableBonus());
        account.setAdditionalBonus(dto.getAdditionalBonus());
        account.setMonthlyPfDeduction(dto.getMonthlyPfDeduction());
        account.setMonthlyTaxDeduction(dto.getMonthlyTaxDeduction());
        account.setEmployerName(dto.getEmployerName());

        // PF/PPF-specific fields
        account.setUanNumber(dto.getUanNumber());
        account.setPfAccountNumber(dto.getPfAccountNumber());
        account.setLinkedBankAccountId(dto.getLinkedBankAccountId());

        // Balance tracking
        account.setBalanceAsOfDate(dto.getBalanceAsOfDate());

        account = accountRepository.save(account);
        log.info("Account updated successfully: id={}", account.getId());

        return enrichResponse(AccountResponseDTO.fromEntity(account));
    }

    // ─── Read ────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountById(Long id) {
        Account account = accountRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Account not found or deleted: " + id));
        return enrichResponse(AccountResponseDTO.fromEntity(account));
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAccountsByProfile(Long profileId) {
        return enrichResponses(accountRepository.findActiveByProfileId(profileId));
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getActiveAccountsByProfile(Long profileId) {
        return enrichResponses(accountRepository.findActiveAccountsByProfile(profileId));
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAccountsByType(Long profileId, Account.AccountType accountType) {
        return enrichResponses(accountRepository.findByProfileIdAndAccountType(profileId, accountType));
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAccountsByBank(Long profileId, String bankName) {
        return enrichResponses(accountRepository.findByProfileIdAndBankName(profileId, bankName));
    }

    @Transactional(readOnly = true)
    public List<String> getDistinctBankNames(Long profileId) {
        return accountRepository.findDistinctBankNamesByProfileId(profileId);
    }

    // ─── Delete (Soft) ──────────────────────────────────────────────────

    @Transactional
    public void deleteAccount(Long id) {
        Account account = accountRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Account not found or deleted: " + id));

        account.softDelete();
        accountRepository.save(account);
        log.info("Account soft-deleted: id={}, name={}", account.getId(), account.getAccountName());
    }

    // ─── Toggle Active Status ────────────────────────────────────────────

    @Transactional
    public AccountResponseDTO toggleAccountStatus(Long id) {
        Account account = accountRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Account not found or deleted: " + id));

        account.setIsActive(!account.getIsActive());
        account = accountRepository.save(account);
        log.info("Account {} status toggled to: {}", id, account.getIsActive() ? "ACTIVE" : "INACTIVE");

        return AccountResponseDTO.fromEntity(account);
    }

    // ─── Balance Update ──────────────────────────────────────────────────

    @Transactional
    public AccountResponseDTO updateBalance(Long id, BigDecimal newBalance) {
        Account account = accountRepository.findActiveById(id)
                .orElseThrow(() -> new RuntimeException("Account not found or deleted: " + id));

        BigDecimal oldBalance = account.getCurrentBalance();
        account.setCurrentBalance(newBalance);
        account = accountRepository.save(account);
        log.info("Account {} balance updated: {} → {}", id, oldBalance, newBalance);

        return AccountResponseDTO.fromEntity(account);
    }

    // ─── Loan-Specific Operations ──────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getActiveLoans(Long profileId) {
        return accountRepository.findActiveLoansByProfileId(profileId)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getLoansByType(Long profileId, Account.LoanType loanType) {
        return accountRepository.findLoansByProfileIdAndLoanType(profileId, loanType)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getLoansWithUpcomingEmi(Long profileId, int daysAhead) {
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = fromDate.plusDays(daysAhead);
        return accountRepository.findLoansWithUpcomingEmi(profileId, fromDate, toDate)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getLoanSummary(Long profileId) {
        BigDecimal totalOutstanding = accountRepository.getTotalOutstandingLoanBalance(profileId);
        BigDecimal totalMonthlyEmi = accountRepository.getTotalMonthlyEmiOutflow(profileId);
        List<AccountResponseDTO> activeLoans = getActiveLoans(profileId);

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalOutstandingBalance", totalOutstanding);
        summary.put("totalMonthlyEmiOutflow", totalMonthlyEmi);
        summary.put("activeLoanCount", activeLoans.size());
        summary.put("loans", activeLoans);
        return summary;
    }

    // ─── Credit Card-Specific Operations ─────────────────────────────────

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getActiveCreditCards(Long profileId) {
        return accountRepository.findActiveCreditCardsByProfileId(profileId)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getCreditCardsByNetwork(Long profileId, Account.CardNetwork cardNetwork) {
        return accountRepository.findCreditCardsByNetwork(profileId, cardNetwork)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getCreditCardsWithUpcomingDue(Long profileId, int daysAhead) {
        LocalDate fromDate = LocalDate.now();
        LocalDate toDate = fromDate.plusDays(daysAhead);
        return accountRepository.findCreditCardsWithUpcomingDue(profileId, fromDate, toDate)
                .stream()
                .map(AccountResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getCreditCardSummary(Long profileId) {
        BigDecimal totalOutstanding = accountRepository.getTotalCreditCardOutstanding(profileId);
        BigDecimal totalCreditLimit = accountRepository.getTotalCreditLimit(profileId);
        BigDecimal totalAvailable = accountRepository.getTotalAvailableCreditLimit(profileId);
        BigDecimal totalDue = accountRepository.getTotalCreditCardDueAmount(profileId);
        List<AccountResponseDTO> activeCards = getActiveCreditCards(profileId);

        BigDecimal utilization = BigDecimal.ZERO;
        if (totalCreditLimit.compareTo(BigDecimal.ZERO) > 0) {
            utilization = totalOutstanding.multiply(new BigDecimal("100"))
                    .divide(totalCreditLimit, 2, java.math.RoundingMode.HALF_UP);
        }

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalCreditLimit", totalCreditLimit);
        summary.put("totalAvailableCreditLimit", totalAvailable);
        summary.put("totalOutstandingAmount", totalOutstanding);
        summary.put("totalDueAmount", totalDue);
        summary.put("overallUtilizationPercentage", utilization);
        summary.put("activeCreditCardCount", activeCards.size());
        summary.put("creditCards", activeCards);
        return summary;
    }

    // ─── Validation ──────────────────────────────────────────────────────

    /**
     * Enrich response DTO with resolved linked bank account name (for PF accounts).
     */
    private AccountResponseDTO enrichResponse(AccountResponseDTO dto) {
        if (dto.getLinkedBankAccountId() != null) {
            accountRepository.findById(dto.getLinkedBankAccountId())
                    .ifPresent(linked -> dto.setLinkedBankAccountName(linked.getAccountName()));
        }
        return dto;
    }

    private List<AccountResponseDTO> enrichResponses(List<Account> accounts) {
        return accounts.stream()
                .map(AccountResponseDTO::fromEntity)
                .map(this::enrichResponse)
                .collect(Collectors.toList());
    }

    private void validateAccountTypeRules(AccountDTO dto) {
        switch (dto.getAccountType()) {
            case FD, RD -> {
                if (dto.getInterestRate() == null) {
                    log.warn("Interest rate not provided for {} account '{}' — recommended to set it", dto.getAccountType(), dto.getAccountName());
                }
                if (dto.getMaturityDate() == null) {
                    log.warn("Maturity date not provided for {} account '{}' — recommended to set it", dto.getAccountType(), dto.getAccountName());
                }
                if (dto.getMaturityDate() != null && dto.getOpeningDate() != null && dto.getMaturityDate().isBefore(dto.getOpeningDate())) {
                    throw new RuntimeException("Maturity date cannot be before opening date");
                }
            }
            case CREDIT_CARD -> {
                // Required fields for credit cards
                if (dto.getCreditLimit() == null) {
                    throw new RuntimeException("Credit limit is required for Credit Card accounts");
                }
                if (dto.getBankName() == null || dto.getBankName().isBlank()) {
                    throw new RuntimeException("Bank/Issuer name is required for Credit Card accounts");
                }
                // Recommended fields — warn only
                if (dto.getCardNetwork() == null) {
                    log.warn("Card network not provided for Credit Card '{}' — recommended to set it (VISA/MASTERCARD/RUPAY/AMEX)", dto.getAccountName());
                }
                if (dto.getCardLastFourDigits() == null) {
                    log.warn("Last 4 digits not provided for Credit Card '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getBillingCycleDay() == null) {
                    log.warn("Billing cycle day not provided for Credit Card '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getPaymentDueDay() == null) {
                    log.warn("Payment due day not provided for Credit Card '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getCardHolderName() == null) {
                    log.warn("Card holder name not provided for Credit Card '{}' — recommended to set it", dto.getAccountName());
                }
                // Cross-field validations
                if (dto.getAvailableCreditLimit() != null && dto.getCreditLimit() != null
                        && dto.getAvailableCreditLimit().compareTo(dto.getCreditLimit()) > 0) {
                    throw new RuntimeException("Available credit limit cannot exceed total credit limit");
                }
                if (dto.getMinimumDueAmount() != null && dto.getTotalDueAmount() != null
                        && dto.getMinimumDueAmount().compareTo(dto.getTotalDueAmount()) > 0) {
                    throw new RuntimeException("Minimum due amount cannot exceed total due amount");
                }
                if (dto.getBillingCycleDay() != null && (dto.getBillingCycleDay() < 1 || dto.getBillingCycleDay() > 28)) {
                    throw new RuntimeException("Billing cycle day must be between 1 and 28");
                }
                if (dto.getPaymentDueDay() != null && (dto.getPaymentDueDay() < 1 || dto.getPaymentDueDay() > 28)) {
                    throw new RuntimeException("Payment due day must be between 1 and 28");
                }
            }
            case LOAN -> {
                // Loan type is mandatory for LOAN accounts
                if (dto.getLoanType() == null) {
                    throw new RuntimeException("Loan type is required for LOAN accounts (e.g., AUTO_LOAN, HOME_LOAN, PERSONAL_LOAN)");
                }
                if (dto.getLoanAmount() == null) {
                    throw new RuntimeException("Loan amount (original sanctioned amount) is required for LOAN accounts");
                }
                if (dto.getEmiAmount() == null) {
                    throw new RuntimeException("EMI amount is required for LOAN accounts");
                }
                if (dto.getLoanTermMonths() == null) {
                    throw new RuntimeException("Loan term (months) is required for LOAN accounts");
                }
                // Recommended fields — warn only
                if (dto.getLoanStartDate() == null) {
                    log.warn("Loan start date not provided for loan '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getOutstandingBalance() == null) {
                    log.warn("Outstanding balance not provided for loan '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getInterestRate() == null) {
                    log.warn("Interest rate not provided for loan '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getNextEmiDueDate() == null) {
                    log.warn("Next EMI due date not provided for loan '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getBalanceTenureMonths() == null) {
                    log.warn("Balance tenure months not provided for loan '{}' — recommended to set it", dto.getAccountName());
                }
                // Cross-field validations
                if (dto.getLoanStartDate() != null && dto.getLoanEndDate() != null
                        && dto.getLoanEndDate().isBefore(dto.getLoanStartDate())) {
                    throw new RuntimeException("Loan end date cannot be before loan start date");
                }
                if (dto.getBalanceTenureMonths() != null && dto.getLoanTermMonths() != null
                        && dto.getBalanceTenureMonths() > dto.getLoanTermMonths()) {
                    throw new RuntimeException("Balance tenure cannot exceed original loan term");
                }
                if (dto.getOutstandingBalance() != null && dto.getLoanAmount() != null
                        && dto.getOutstandingBalance().compareTo(dto.getLoanAmount()) > 0) {
                    throw new RuntimeException("Outstanding balance cannot exceed original loan amount");
                }
                if (dto.getEmiDayOfMonth() != null && (dto.getEmiDayOfMonth() < 1 || dto.getEmiDayOfMonth() > 28)) {
                    throw new RuntimeException("EMI day of month must be between 1 and 28");
                }
            }
            case SALARY, SAVINGS, CURRENT -> {
                if (dto.getBankName() == null || dto.getBankName().isBlank()) {
                    log.warn("Bank name not provided for {} account '{}' — recommended to set it", dto.getAccountType(), dto.getAccountName());
                }
            }
            case PF -> {
                if (dto.getUanNumber() == null || dto.getUanNumber().isBlank()) {
                    log.warn("UAN number not provided for PF account '{}' — strongly recommended to set it", dto.getAccountName());
                }
                if (dto.getPfAccountNumber() == null || dto.getPfAccountNumber().isBlank()) {
                    log.warn("PF account number not provided for PF account '{}' — recommended to set it", dto.getAccountName());
                }
            }
            case PPF -> {
                if (dto.getPfAccountNumber() == null || dto.getPfAccountNumber().isBlank()) {
                    log.warn("PPF account number not provided for PPF account '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getInterestRate() == null) {
                    log.warn("Interest rate not provided for PPF account '{}' — recommended to set it", dto.getAccountName());
                }
                if (dto.getMaturityDate() == null) {
                    log.warn("Maturity date not provided for PPF account '{}' — recommended to set it", dto.getAccountName());
                }
            }
            default -> { /* No special validation */ }
        }
    }
}

