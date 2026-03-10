package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.TransactionDTO;
import com.afuturix.pfems.entity.Account;
import com.afuturix.pfems.entity.Transaction;
import com.afuturix.pfems.entity.UserProfile;
import com.afuturix.pfems.repository.AccountRepository;
import com.afuturix.pfems.repository.TransactionRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserProfileRepository userProfileRepository;
    private final AccountRepository accountRepository;
    private final RetroactiveChangeService retroactiveChangeService;

    /**
     * Create a manual transaction (debit or credit) and update the account balance.
     */
    @Transactional
    public Transaction createTransaction(TransactionDTO dto) {
        log.info("Creating manual transaction for profile {} on account {}", dto.getProfileId(), dto.getAccountId());

        UserProfile profile = userProfileRepository.findById(dto.getProfileId())
                .orElseThrow(() -> new RuntimeException("Profile not found: " + dto.getProfileId()));

        Account account = accountRepository.findActiveById(dto.getAccountId())
                .orElseThrow(() -> new RuntimeException("Active account not found: " + dto.getAccountId()));

        // Validate that at least one of debit or credit is provided
        BigDecimal debit = dto.getDebitAmount() != null ? dto.getDebitAmount() : BigDecimal.ZERO;
        BigDecimal credit = dto.getCreditAmount() != null ? dto.getCreditAmount() : BigDecimal.ZERO;

        if (debit.compareTo(BigDecimal.ZERO) == 0 && credit.compareTo(BigDecimal.ZERO) == 0) {
            throw new IllegalArgumentException("Either debitAmount or creditAmount must be greater than zero");
        }
        if (debit.compareTo(BigDecimal.ZERO) > 0 && credit.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalArgumentException("A transaction cannot have both debit and credit amounts. Use separate entries.");
        }

        // Build transaction entity
        Transaction transaction = Transaction.builder()
                .profile(profile)
                .account(account)
                .transactionType(dto.getTransactionType())
                .referenceType(dto.getReferenceType())
                .referenceId(0L) // Manual transaction — no linked entity
                .debitAmount(debit)
                .creditAmount(credit)
                .transactionDate(dto.getTransactionDate())
                .entryDate(LocalDate.now())
                .description(dto.getDescription())
                .build();

        transaction = transactionRepository.save(transaction);
        log.info("Transaction {} saved successfully", transaction.getId());

        // ── Account-type-aware balance update ──
        updateAccountBalance(account, credit, debit, dto.getTransactionDate());
        accountRepository.save(account);

        // If the transaction date is more than 7 days in the past, trigger retroactive recalculation
        if (dto.getTransactionDate().isBefore(LocalDate.now().minusDays(7))) {
            log.info("Retroactive transaction detected — queuing recalculation");
            retroactiveChangeService.queueRecalculation(
                    dto.getProfileId(),
                    "TRANSACTION",
                    transaction.getId(),
                    dto.getTransactionDate(),
                    dto.getTransactionDate()
            );
        }

        return transaction;
    }

    /**
     * Delete a manual transaction and reverse its impact on the account balance.
     * Only manual transactions (referenceId == 0) can be deleted.
     */
    @Transactional
    public void deleteTransaction(Long transactionId) {
        log.info("Deleting transaction {}", transactionId);

        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + transactionId));

        // Only allow deletion of manual transactions
        if (transaction.getReferenceId() != null && transaction.getReferenceId() != 0L) {
            throw new IllegalArgumentException(
                    "Cannot delete system-generated transactions (linked to " +
                    transaction.getReferenceType() + " #" + transaction.getReferenceId() +
                    "). Delete the source record instead.");
        }

        // Reverse the balance impact on the account
        if (transaction.getAccount() != null) {
            Account account = transaction.getAccount();
            BigDecimal debit = transaction.getDebitAmount() != null ? transaction.getDebitAmount() : BigDecimal.ZERO;
            BigDecimal credit = transaction.getCreditAmount() != null ? transaction.getCreditAmount() : BigDecimal.ZERO;

            // Reverse: swap debit/credit to undo the original transaction
            updateAccountBalance(account, debit, credit, LocalDate.now());
            accountRepository.save(account);
        }

        transactionRepository.delete(transaction);
        log.info("Transaction {} deleted successfully", transactionId);
    }

    /**
     * Updates account balance based on account type:
     * - LOAN: credit reduces outstandingBalance; debit increases it
     * - CREDIT_CARD: credit reduces outstandingAmount; debit increases it
     * - All others (SALARY, SAVINGS, PF, PPF, FD, RD, etc.): credit adds to balance, debit reduces balance
     * Also updates balanceAsOfDate.
     */
    private void updateAccountBalance(Account account, BigDecimal credit, BigDecimal debit, LocalDate transactionDate) {
        if (account.isLoanAccount()) {
            BigDecimal outstanding = account.getOutstandingBalance() != null ? account.getOutstandingBalance() : BigDecimal.ZERO;
            BigDecimal newOutstanding = outstanding.subtract(credit).add(debit);
            log.info("Loan account {} outstanding updated: {} -> {}", account.getId(), outstanding, newOutstanding);
            account.setOutstandingBalance(newOutstanding);
        } else if (account.isCreditCardAccount()) {
            BigDecimal outstanding = account.getOutstandingAmount() != null ? account.getOutstandingAmount() : BigDecimal.ZERO;
            BigDecimal newOutstanding = outstanding.subtract(credit).add(debit);
            log.info("Credit Card {} outstanding updated: {} -> {}", account.getId(), outstanding, newOutstanding);
            account.setOutstandingAmount(newOutstanding);
            // Also update available credit limit
            if (account.getCreditLimit() != null) {
                account.setAvailableCreditLimit(account.getCreditLimit().subtract(newOutstanding.max(BigDecimal.ZERO)));
            }
        } else {
            // Standard accounts: credit adds, debit subtracts
            BigDecimal currentBalance = account.getCurrentBalance() != null ? account.getCurrentBalance() : BigDecimal.ZERO;
            BigDecimal newBalance = currentBalance.add(credit).subtract(debit);
            log.info("Account {} balance updated: {} -> {}", account.getId(), currentBalance, newBalance);
            account.setCurrentBalance(newBalance);
        }

        // Update balance-as-of-date to the transaction date (or today if it's a future date)
        LocalDate effectiveDate = transactionDate.isAfter(LocalDate.now()) ? LocalDate.now() : transactionDate;
        if (account.getBalanceAsOfDate() == null || effectiveDate.isAfter(account.getBalanceAsOfDate()) || effectiveDate.isEqual(account.getBalanceAsOfDate())) {
            account.setBalanceAsOfDate(effectiveDate);
        }
    }
}

