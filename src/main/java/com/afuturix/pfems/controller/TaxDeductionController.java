package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.TaxDeductionRecordDTO;
import com.afuturix.pfems.entity.TaxDeductionRecord;
import com.afuturix.pfems.service.TaxDeductionRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/tax-deductions")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Tax Deduction Tracker", description = "Track monthly TDS deductions and 26AS submission status")
public class TaxDeductionController {

    private final TaxDeductionRecordService taxService;

    @PostMapping
    @Operation(summary = "Create a single tax deduction record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TaxDeductionRecord> create(@Valid @RequestBody TaxDeductionRecordDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taxService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a tax deduction record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<TaxDeductionRecord> update(@PathVariable Long id, @Valid @RequestBody TaxDeductionRecordDTO dto) {
        return ResponseEntity.ok(taxService.update(id, dto));
    }

    @PostMapping("/bulk")
    @Operation(summary = "Bulk create tax deduction records for multiple months",
               description = "Create TDS records for specified months with the same amount. Useful for entering quarterly/yearly TDS at once.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TaxDeductionRecord>> bulkCreate(@Valid @RequestBody TaxDeductionRecordDTO.BulkCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(taxService.bulkCreate(req));
    }

    @PatchMapping("/mark-submitted")
    @Operation(summary = "Mark tax records as submitted to 26AS",
               description = "Update pending tax records to submitted status with the submission date. Use this when TDS reflects in Form 26AS.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> markSubmitted(@Valid @RequestBody TaxDeductionRecordDTO.MarkSubmittedRequest req) {
        int count = taxService.markAsSubmitted(req);
        return ResponseEntity.ok(Map.of("success", true, "updatedCount", count, "message", count + " records marked as submitted to 26AS"));
    }

    @GetMapping("/profile/{profileId}")
    @Operation(summary = "Get all tax deduction records for a profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TaxDeductionRecord>> getAllByProfile(
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        return ResponseEntity.ok(taxService.getAllByProfile(profileId));
    }

    @GetMapping("/profile/{profileId}/fy/{financialYear}")
    @Operation(summary = "Get tax deduction records by financial year")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TaxDeductionRecord>> getByFinancialYear(
            @PathVariable Long profileId,
            @Parameter(description = "Financial year, e.g. 2025-26") @PathVariable String financialYear) {
        return ResponseEntity.ok(taxService.getByProfileAndFinancialYear(profileId, financialYear));
    }

    @GetMapping("/profile/{profileId}/pending")
    @Operation(summary = "Get tax records pending 26AS submission")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TaxDeductionRecord>> getPending(@PathVariable Long profileId) {
        return ResponseEntity.ok(taxService.getPendingSubmissions(profileId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a tax deduction record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        taxService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

