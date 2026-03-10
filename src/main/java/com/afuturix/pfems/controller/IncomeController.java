package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.IncomeRecordDTO;
import com.afuturix.pfems.entity.IncomeRecord;
import com.afuturix.pfems.service.IncomeRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/income")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Income Management", description = "APIs for managing income records (Salary, Bonus, etc.)")
public class IncomeController {

    private final IncomeRecordService incomeRecordService;

    @PostMapping
    @Operation(summary = "Create income record",
               description = "Create a new income record. If transaction_date is in the past, triggers recalculation.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomeRecord> createIncome(@Valid @RequestBody IncomeRecordDTO dto) {
        IncomeRecord income = incomeRecordService.createIncomeRecord(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(income);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update income record",
               description = "Update existing income record. If transaction_date changes, triggers recalculation.")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomeRecord> updateIncome(@PathVariable Long id,
                                                      @Valid @RequestBody IncomeRecordDTO dto) {
        IncomeRecord income = incomeRecordService.updateIncomeRecord(id, dto);
        return ResponseEntity.ok(income);
    }

    @GetMapping("/profile/{profileId}")
    @Operation(summary = "Get income records by profile",
               description = "Retrieve all income records for a specific user profile")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<IncomeRecord>> getIncomeByProfile(@PathVariable Long profileId) {
        List<IncomeRecord> incomes = incomeRecordService.getIncomeRecordsByProfile(profileId);
        return ResponseEntity.ok(incomes);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get income record by ID")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<IncomeRecord> getIncomeById(@PathVariable Long id) {
        IncomeRecord income = incomeRecordService.getIncomeRecordById(id);
        return ResponseEntity.ok(income);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete income record", description = "Soft delete income record")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteIncome(@PathVariable Long id) {
        incomeRecordService.deleteIncomeRecord(id);
        return ResponseEntity.noContent().build();
    }
}

