package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.MonthlySummaryDTO;
import com.afuturix.pfems.repository.ExpenseRepository;
import com.afuturix.pfems.repository.IncomeRecordRepository;
import com.afuturix.pfems.repository.InvestmentRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Financial Calculation Service - Transaction-date aware calculations
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FinancialCalculationService {

    private final IncomeRecordRepository incomeRecordRepository;
    private final ExpenseRepository expenseRepository;
    private final InvestmentRepository investmentRepository;
    private final UserProfileRepository userProfileRepository;

    @Transactional(readOnly = true)
    public MonthlySummaryDTO calculateMonthlySummary(Long profileId, LocalDate startDate, LocalDate endDate) {
        log.info("Calculating monthly summary for profile {} from {} to {}", profileId, startDate, endDate);

        var profile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found: " + profileId));

        // Income calculations
        var incomes = incomeRecordRepository.findByProfileIdAndDateRange(profileId, startDate, endDate);
        BigDecimal totalGrossIncome = incomes.stream()
                .map(i -> i.getGrossAmount() != null ? i.getGrossAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalNetIncome = incomes.stream()
                .map(i -> i.getNetAmount() != null ? i.getNetAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalTaxDeducted = incomes.stream()
                .map(i -> i.getTaxDeducted() != null ? i.getTaxDeducted() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPfEmployee = incomes.stream()
                .map(i -> i.getPfEmployee() != null ? i.getPfEmployee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalPfEmployer = incomes.stream()
                .map(i -> i.getPfEmployer() != null ? i.getPfEmployer() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Expense calculations
        var expenses = expenseRepository.findByProfileIdAndDateRange(profileId, startDate, endDate);
        BigDecimal totalExpenses = expenses.stream()
                .map(e -> e.getAmount() != null ? e.getAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Investment calculations
        var investments = investmentRepository.findActiveInvestmentsByProfile(profileId);
        BigDecimal totalInvestments = investments.stream()
                .map(i -> i.getPrincipalAmount() != null ? i.getPrincipalAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Net savings
        BigDecimal netSavings = totalNetIncome.subtract(totalExpenses);

        // PF Growth
        BigDecimal pfGrowth = totalPfEmployee.add(totalPfEmployer);

        // Savings rate
        BigDecimal savingsRate = BigDecimal.ZERO;
        if (totalGrossIncome.compareTo(BigDecimal.ZERO) > 0) {
            savingsRate = netSavings.divide(totalGrossIncome, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal.valueOf(100));
        }

        return MonthlySummaryDTO.builder()
                .profileId(profileId)
                .profileName(profile.getFullName())
                .periodStart(startDate)
                .periodEnd(endDate)
                .totalGrossIncome(totalGrossIncome)
                .totalNetIncome(totalNetIncome)
                .totalTaxDeducted(totalTaxDeducted)
                .totalPfEmployee(totalPfEmployee)
                .totalPfEmployer(totalPfEmployer)
                .totalExpenses(totalExpenses)
                .totalInvestments(totalInvestments)
                .netSavings(netSavings)
                .pfGrowth(pfGrowth)
                .savingsRate(savingsRate)
                .build();
    }

    /**
     * Recalculate all summaries from a specific date onwards
     * This is triggered when a retroactive transaction is added/modified
     */
    @Transactional
    public void recalculateFromDate(Long profileId, LocalDate fromDate) {
        log.info("Triggering recalculation for profile {} from date {}", profileId, fromDate);
        // This would trigger summary table updates or cache invalidation
        // Implementation depends on whether we maintain pre-calculated summaries
    }
}

