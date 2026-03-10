package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.PfRecordDTO;
import com.afuturix.pfems.entity.PfRecord;
import com.afuturix.pfems.service.PfRecordService;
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
@RequestMapping("/api/v1/pf-records")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "PF Tracker", description = "Track monthly PF contributions and EPF passbook submission status")
public class PfController {

    private final PfRecordService pfService;

    @PostMapping
    @Operation(summary = "Create a single PF record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PfRecord> create(@Valid @RequestBody PfRecordDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pfService.create(dto));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a PF record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<PfRecord> update(@PathVariable Long id, @Valid @RequestBody PfRecordDTO dto) {
        return ResponseEntity.ok(pfService.update(id, dto));
    }

    @PostMapping("/bulk")
    @Operation(summary = "Bulk create PF records for multiple months",
               description = "Create PF contribution records for specified months with the same amounts. Useful for entering quarterly/yearly PF at once.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PfRecord>> bulkCreate(@Valid @RequestBody PfRecordDTO.BulkCreateRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pfService.bulkCreate(req));
    }

    @PatchMapping("/mark-submitted")
    @Operation(summary = "Mark PF records as submitted to passbook",
               description = "Update pending PF records to submitted status. Use this when contributions reflect in EPF passbook.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Map<String, Object>> markSubmitted(@Valid @RequestBody PfRecordDTO.MarkSubmittedRequest req) {
        int count = pfService.markAsSubmitted(req);
        return ResponseEntity.ok(Map.of("success", true, "updatedCount", count, "message", count + " records marked as submitted to passbook"));
    }

    @GetMapping("/profile/{profileId}")
    @Operation(summary = "Get all PF records for a profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PfRecord>> getAllByProfile(
            @Parameter(description = "Profile ID") @PathVariable Long profileId) {
        return ResponseEntity.ok(pfService.getAllByProfile(profileId));
    }

    @GetMapping("/profile/{profileId}/year/{year}")
    @Operation(summary = "Get PF records by year")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PfRecord>> getByYear(
            @PathVariable Long profileId,
            @Parameter(description = "Calendar year") @PathVariable Integer year) {
        return ResponseEntity.ok(pfService.getByProfileAndYear(profileId, year));
    }

    @GetMapping("/profile/{profileId}/pending")
    @Operation(summary = "Get PF records pending passbook submission")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<PfRecord>> getPending(@PathVariable Long profileId) {
        return ResponseEntity.ok(pfService.getPendingSubmissions(profileId));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a PF record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pfService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

