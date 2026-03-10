package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.MonthlySummaryDTO;
import com.afuturix.pfems.service.FinancialCalculationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/summary")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Financial Summary", description = "APIs for financial summaries and reports")
public class SummaryController {

    private final FinancialCalculationService financialCalculationService;

    @GetMapping("/monthly")
    @Operation(
        summary = "Get monthly financial summary",
        description = "Returns comprehensive monthly summary including net savings, total tax, and PF growth. " +
                      "Calculations are based on transaction_date, not entry_date."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MonthlySummaryDTO> getMonthlySummary(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId,

            @Parameter(description = "Start date (yyyy-MM-dd)", example = "2026-03-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", example = "2026-03-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        MonthlySummaryDTO summary = financialCalculationService.calculateMonthlySummary(
                profileId, startDate, endDate);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/current-month")
    @Operation(summary = "Get current month summary",
               description = "Returns financial summary for current month")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MonthlySummaryDTO> getCurrentMonthSummary(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId
    ) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        MonthlySummaryDTO summary = financialCalculationService.calculateMonthlySummary(
                profileId, startDate, endDate);
        return ResponseEntity.ok(summary);
    }

    @GetMapping("/previous-month")
    @Operation(summary = "Get previous month summary")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<MonthlySummaryDTO> getPreviousMonthSummary(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId
    ) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusMonths(1).withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(1).minusDays(1);

        MonthlySummaryDTO summary = financialCalculationService.calculateMonthlySummary(
                profileId, startDate, endDate);
        return ResponseEntity.ok(summary);
    }
}

