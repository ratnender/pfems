package com.afuturix.pfems.controller;

import com.afuturix.pfems.service.EmailService;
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
@RequestMapping("/api/v1/statements")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Statements & Reports", description = "APIs for generating and exporting financial statements")
public class StatementController {

    private final EmailService emailService;

    @PostMapping("/export")
    @Operation(
        summary = "Trigger detailed statement email",
        description = "Generate and send a detailed PDF/HTML financial statement to the user's email. " +
                      "Uses delta detection - won't send duplicate emails if content is unchanged."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> exportStatement(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId,

            @Parameter(description = "Start date (yyyy-MM-dd)", example = "2026-03-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", example = "2026-03-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        emailService.sendMonthlyReport(profileId, startDate, endDate);
        return ResponseEntity.ok("Statement generation initiated. Email will be sent shortly.");
    }

    @PostMapping("/export/current-month")
    @Operation(summary = "Export current month statement via email")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> exportCurrentMonthStatement(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId
    ) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(now.lengthOfMonth());

        emailService.sendMonthlyReport(profileId, startDate, endDate);
        return ResponseEntity.ok("Current month statement generation initiated.");
    }

    @PostMapping("/export/previous-month")
    @Operation(summary = "Export previous month statement via email")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<String> exportPreviousMonthStatement(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId
    ) {
        LocalDate now = LocalDate.now();
        LocalDate startDate = now.minusMonths(1).withDayOfMonth(1);
        LocalDate endDate = now.withDayOfMonth(1).minusDays(1);

        emailService.sendMonthlyReport(profileId, startDate, endDate);
        return ResponseEntity.ok("Previous month statement generation initiated.");
    }
}

