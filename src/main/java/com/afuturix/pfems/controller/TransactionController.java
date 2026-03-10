package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.TransactionDTO;
import com.afuturix.pfems.entity.Transaction;
import com.afuturix.pfems.repository.TransactionRepository;
import com.afuturix.pfems.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Transactions", description = "Unified transaction ledger APIs - Immutable audit trail")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final TransactionService transactionService;

    @GetMapping
    @Operation(
        summary = "Get transactions by profile and date range",
        description = "Retrieve all transactions for a profile within specified date range. " +
                      "Results are ordered by transaction_date (not entry_date)."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Transaction>> getTransactions(
            @Parameter(description = "User profile ID")
            @RequestParam Long profileId,

            @Parameter(description = "Start date (yyyy-MM-dd)", example = "2026-03-01")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @Parameter(description = "End date (yyyy-MM-dd)", example = "2026-03-31")
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate
    ) {
        List<Transaction> transactions = transactionRepository.findByProfileIdAndDateRange(
                profileId, startDate, endDate);
        return ResponseEntity.ok(transactions);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get transaction by ID")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Transaction> getTransactionById(@PathVariable Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transaction not found: " + id));
        return ResponseEntity.ok(transaction);
    }

    @PostMapping
    @Operation(
        summary = "Create a manual debit or credit transaction",
        description = "Create a new debit/credit transaction against a specific account. " +
                      "The account balance is updated automatically. " +
                      "If the transaction date is in the past (>7 days), a retroactive recalculation is triggered."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Transaction> createTransaction(@Valid @RequestBody TransactionDTO dto) {
        Transaction transaction = transactionService.createTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(transaction);
    }

    @DeleteMapping("/{id}")
    @Operation(
        summary = "Delete a manual transaction",
        description = "Delete a manually-created transaction and reverse its impact on the account balance. " +
                      "System-generated transactions (linked to income, expense, etc.) cannot be deleted here — " +
                      "delete the source record instead."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }
}

