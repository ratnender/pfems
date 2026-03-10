package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    @Query("SELECT e FROM Expense e WHERE e.profile.id = :profileId AND e.deletedAt IS NULL ORDER BY e.transactionDate DESC")
    List<Expense> findActiveByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT e FROM Expense e WHERE e.profile.id = :profileId AND e.transactionDate BETWEEN :startDate AND :endDate AND e.deletedAt IS NULL")
    List<Expense> findByProfileIdAndDateRange(@Param("profileId") Long profileId,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.profile.id = :profileId AND e.transactionDate BETWEEN :startDate AND :endDate AND e.deletedAt IS NULL")
    BigDecimal calculateTotalExpensesForPeriod(@Param("profileId") Long profileId,
                                                @Param("startDate") LocalDate startDate,
                                                @Param("endDate") LocalDate endDate);

    @Query("SELECT e FROM Expense e WHERE e.isRecurring = true AND e.deletedAt IS NULL")
    List<Expense> findAllRecurringExpenses();
}

