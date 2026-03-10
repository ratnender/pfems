package com.afuturix.pfems.dto;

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
public class MonthlySummaryDTO {

    private Long profileId;
    private String profileName;
    private LocalDate periodStart;
    private LocalDate periodEnd;

    // Income
    private BigDecimal totalGrossIncome;
    private BigDecimal totalNetIncome;
    private BigDecimal totalTaxDeducted;
    private BigDecimal totalPfEmployee;
    private BigDecimal totalPfEmployer;

    // Expenses
    private BigDecimal totalExpenses;
    private BigDecimal recurringExpenses;
    private BigDecimal oneTimeExpenses;
    private BigDecimal insuranceExpenses;
    private BigDecimal emiExpenses;

    // Investments
    private BigDecimal totalInvestments;
    private BigDecimal activeInvestmentsValue;

    // Summary
    private BigDecimal netSavings; // netIncome - totalExpenses
    private BigDecimal pfGrowth; // pfEmployee + pfEmployer
    private BigDecimal savingsRate; // (netSavings / totalGrossIncome) * 100
}

