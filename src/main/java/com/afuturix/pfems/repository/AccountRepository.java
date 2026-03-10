package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.deletedAt IS NULL ORDER BY a.accountType, a.accountName")
    List<Account> findActiveByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.isActive = true AND a.deletedAt IS NULL ORDER BY a.accountType, a.accountName")
    List<Account> findActiveAccountsByProfile(@Param("profileId") Long profileId);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = :accountType AND a.deletedAt IS NULL ORDER BY a.accountName")
    List<Account> findByProfileIdAndAccountType(@Param("profileId") Long profileId, @Param("accountType") Account.AccountType accountType);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.bankName = :bankName AND a.deletedAt IS NULL ORDER BY a.accountType")
    List<Account> findByProfileIdAndBankName(@Param("profileId") Long profileId, @Param("bankName") String bankName);

    @Query("SELECT a FROM Account a WHERE a.id = :id AND a.deletedAt IS NULL")
    Optional<Account> findActiveById(@Param("id") Long id);

    @Query("SELECT DISTINCT a.bankName FROM Account a WHERE a.profile.id = :profileId AND a.bankName IS NOT NULL AND a.deletedAt IS NULL ORDER BY a.bankName")
    List<String> findDistinctBankNamesByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT COUNT(a) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = :accountType AND a.deletedAt IS NULL")
    long countByProfileIdAndAccountType(@Param("profileId") Long profileId, @Param("accountType") Account.AccountType accountType);

    boolean existsByAccountNumberAndProfileId(String accountNumber, Long profileId);

    // ─── Loan-Specific Queries ───────────────────────────────────────────

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'LOAN' AND a.isActive = true AND a.deletedAt IS NULL ORDER BY a.nextEmiDueDate")
    List<Account> findActiveLoansByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'LOAN' AND a.loanType = :loanType AND a.deletedAt IS NULL ORDER BY a.loanStartDate")
    List<Account> findLoansByProfileIdAndLoanType(@Param("profileId") Long profileId, @Param("loanType") Account.LoanType loanType);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'LOAN' AND a.nextEmiDueDate BETWEEN :fromDate AND :toDate AND a.isActive = true AND a.deletedAt IS NULL ORDER BY a.nextEmiDueDate")
    List<Account> findLoansWithUpcomingEmi(@Param("profileId") Long profileId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    @Query("SELECT COALESCE(SUM(a.outstandingBalance), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'LOAN' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalOutstandingLoanBalance(@Param("profileId") Long profileId);

    @Query("SELECT COALESCE(SUM(a.emiAmount), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'LOAN' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalMonthlyEmiOutflow(@Param("profileId") Long profileId);

    // ─── Credit Card-Specific Queries ────────────────────────────────────

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.isActive = true AND a.deletedAt IS NULL ORDER BY a.nextPaymentDueDate")
    List<Account> findActiveCreditCardsByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.cardNetwork = :cardNetwork AND a.deletedAt IS NULL ORDER BY a.accountName")
    List<Account> findCreditCardsByNetwork(@Param("profileId") Long profileId, @Param("cardNetwork") Account.CardNetwork cardNetwork);

    @Query("SELECT a FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.nextPaymentDueDate BETWEEN :fromDate AND :toDate AND a.isActive = true AND a.deletedAt IS NULL ORDER BY a.nextPaymentDueDate")
    List<Account> findCreditCardsWithUpcomingDue(@Param("profileId") Long profileId, @Param("fromDate") LocalDate fromDate, @Param("toDate") LocalDate toDate);

    @Query("SELECT COALESCE(SUM(a.outstandingAmount), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalCreditCardOutstanding(@Param("profileId") Long profileId);

    @Query("SELECT COALESCE(SUM(a.creditLimit), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalCreditLimit(@Param("profileId") Long profileId);

    @Query("SELECT COALESCE(SUM(a.availableCreditLimit), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalAvailableCreditLimit(@Param("profileId") Long profileId);

    @Query("SELECT COALESCE(SUM(a.totalDueAmount), 0) FROM Account a WHERE a.profile.id = :profileId AND a.accountType = 'CREDIT_CARD' AND a.isActive = true AND a.deletedAt IS NULL")
    BigDecimal getTotalCreditCardDueAmount(@Param("profileId") Long profileId);
}

