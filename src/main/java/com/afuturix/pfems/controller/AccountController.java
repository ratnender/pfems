package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.AccountDTO;
import com.afuturix.pfems.dto.AccountResponseDTO;
import com.afuturix.pfems.entity.Account;
import com.afuturix.pfems.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@SecurityRequirement(name = "Bearer Authentication")
@Tag(name = "Account Management", description = "APIs for managing financial accounts — Salary, Savings, PPF, FD, RD, Credit Card, NPS, Demat, Loan, etc. " +
        "Accounts must be created before linking them to income records, expenses, or investments.")
public class AccountController {

    private final AccountService accountService;

    // ─── Create ──────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
            summary = "Create a new account",
            description = "Create a financial account for a user profile. Supported types: " +
                    "SALARY, SAVINGS, CURRENT, PPF, FD, RD, NPS, DEMAT, WALLET, CREDIT_CARD, LOAN, INVESTMENT, OTHER. " +
                    "For FD/RD/PPF, it's recommended to provide interest_rate and maturity_date. " +
                    "For Credit Card, provide credit_limit. " +
                    "Account must be created before adding income/expenses linked to it."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Account created successfully",
                    content = @Content(schema = @Schema(implementation = AccountResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Validation error (e.g., duplicate account number, missing fields)"),
            @ApiResponse(responseCode = "401", description = "Unauthorized — JWT token missing or invalid")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AccountResponseDTO> createAccount(@Valid @RequestBody AccountDTO dto) {
        AccountResponseDTO response = accountService.createAccount(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ─── Update ──────────────────────────────────────────────────────────

    @PutMapping("/{id}")
    @Operation(
            summary = "Update an existing account",
            description = "Update account details. Account type can be changed. Soft-deleted accounts cannot be updated."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account updated successfully"),
            @ApiResponse(responseCode = "404", description = "Account not found or deleted")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AccountResponseDTO> updateAccount(
            @Parameter(description = "Account ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody AccountDTO dto) {
        AccountResponseDTO response = accountService.updateAccount(id, dto);
        return ResponseEntity.ok(response);
    }

    // ─── Read ────────────────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Get account by ID", description = "Retrieve a single account by its ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account found"),
            @ApiResponse(responseCode = "404", description = "Account not found or deleted")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AccountResponseDTO> getAccountById(
            @Parameter(description = "Account ID", example = "1") @PathVariable Long id) {
        AccountResponseDTO response = accountService.getAccountById(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile/{profileId}")
    @Operation(
            summary = "Get all accounts for a profile",
            description = "Retrieve all non-deleted accounts for a user profile, ordered by account type and name"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of accounts",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = AccountResponseDTO.class))))
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getAccountsByProfile(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        List<AccountResponseDTO> accounts = accountService.getAccountsByProfile(profileId);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/profile/{profileId}/active")
    @Operation(
            summary = "Get active accounts for a profile",
            description = "Retrieve only active (not deactivated or deleted) accounts for a profile"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getActiveAccountsByProfile(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        List<AccountResponseDTO> accounts = accountService.getActiveAccountsByProfile(profileId);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/profile/{profileId}/type/{accountType}")
    @Operation(
            summary = "Get accounts by type",
            description = "Filter accounts by type (e.g., get all SAVINGS accounts, or all FD accounts)"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getAccountsByType(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Account type", example = "SAVINGS",
                    schema = @Schema(allowableValues = {"SALARY", "SAVINGS", "CURRENT", "PF", "PPF", "FD", "RD", "NPS", "DEMAT", "WALLET", "CREDIT_CARD", "LOAN", "INVESTMENT", "OTHER"}))
            @PathVariable Account.AccountType accountType) {
        List<AccountResponseDTO> accounts = accountService.getAccountsByType(profileId, accountType);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/profile/{profileId}/bank/{bankName}")
    @Operation(
            summary = "Get accounts by bank name",
            description = "Filter accounts by bank/institution name (e.g., get all HDFC Bank accounts)"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getAccountsByBank(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Bank name", example = "HDFC Bank") @PathVariable String bankName) {
        List<AccountResponseDTO> accounts = accountService.getAccountsByBank(profileId, bankName);
        return ResponseEntity.ok(accounts);
    }

    @GetMapping("/profile/{profileId}/banks")
    @Operation(
            summary = "Get all bank names for a profile",
            description = "Returns a distinct list of bank/institution names linked to a profile's accounts"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<String>> getBankNames(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        List<String> banks = accountService.getDistinctBankNames(profileId);
        return ResponseEntity.ok(banks);
    }

    // ─── Delete ──────────────────────────────────────────────────────────

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete account", description = "Soft-delete an account. It will no longer appear in active lists but remains in the database.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Account deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Account not found or already deleted")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Void> deleteAccount(
            @Parameter(description = "Account ID", example = "1") @PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }

    // ─── Status & Balance ────────────────────────────────────────────────

    @PatchMapping("/{id}/toggle-status")
    @Operation(
            summary = "Toggle account active/inactive status",
            description = "Toggle an account between active and inactive. Inactive accounts won't show in dropdowns but are not deleted."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AccountResponseDTO> toggleAccountStatus(
            @Parameter(description = "Account ID", example = "1") @PathVariable Long id) {
        AccountResponseDTO response = accountService.toggleAccountStatus(id);
        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/balance")
    @Operation(
            summary = "Update account balance",
            description = "Manually update the current balance of an account"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<AccountResponseDTO> updateBalance(
            @Parameter(description = "Account ID", example = "1") @PathVariable Long id,
            @Parameter(description = "New balance amount", example = "250000.00") @RequestParam BigDecimal balance) {
        AccountResponseDTO response = accountService.updateBalance(id, balance);
        return ResponseEntity.ok(response);
    }

    // ─── Loan-Specific Endpoints ─────────────────────────────────────────

    @GetMapping("/profile/{profileId}/loans")
    @Operation(
            summary = "Get all active loans for a profile",
            description = "Retrieve all active loan accounts (Auto Loan, Home Loan, Personal Loan, etc.) ordered by next EMI due date"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getActiveLoans(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        List<AccountResponseDTO> loans = accountService.getActiveLoans(profileId);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/profile/{profileId}/loans/type/{loanType}")
    @Operation(
            summary = "Get loans by loan type",
            description = "Filter loan accounts by loan type (e.g., AUTO_LOAN, HOME_LOAN, PERSONAL_LOAN)"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getLoansByType(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Loan type", example = "AUTO_LOAN",
                    schema = @Schema(allowableValues = {"AUTO_LOAN", "HOME_LOAN", "PERSONAL_LOAN", "EDUCATION_LOAN", "GOLD_LOAN",
                            "BUSINESS_LOAN", "LOAN_AGAINST_PROPERTY", "LOAN_AGAINST_FD", "CREDIT_CARD_LOAN", "TWO_WHEELER_LOAN", "OTHER"}))
            @PathVariable Account.LoanType loanType) {
        List<AccountResponseDTO> loans = accountService.getLoansByType(profileId, loanType);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/profile/{profileId}/loans/upcoming-emi")
    @Operation(
            summary = "Get loans with upcoming EMI dues",
            description = "Retrieve loans with EMI due within the next N days (default 30). Useful for payment reminders."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getLoansWithUpcomingEmi(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Number of days ahead to check (default 30)", example = "30") @RequestParam(defaultValue = "30") int daysAhead) {
        List<AccountResponseDTO> loans = accountService.getLoansWithUpcomingEmi(profileId, daysAhead);
        return ResponseEntity.ok(loans);
    }

    @GetMapping("/profile/{profileId}/loans/summary")
    @Operation(
            summary = "Get loan summary dashboard",
            description = "Returns aggregated loan overview: total outstanding balance, total monthly EMI outflow, active loan count, and list of all active loans"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<java.util.Map<String, Object>> getLoanSummary(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        java.util.Map<String, Object> summary = accountService.getLoanSummary(profileId);
        return ResponseEntity.ok(summary);
    }

    // ─── Credit Card-Specific Endpoints ──────────────────────────────────

    @GetMapping("/profile/{profileId}/credit-cards")
    @Operation(
            summary = "Get all active credit cards for a profile",
            description = "Retrieve all active credit card accounts ordered by next payment due date"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getActiveCreditCards(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        List<AccountResponseDTO> cards = accountService.getActiveCreditCards(profileId);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/profile/{profileId}/credit-cards/network/{cardNetwork}")
    @Operation(
            summary = "Get credit cards by network",
            description = "Filter credit cards by card network (VISA, MASTERCARD, RUPAY, AMEX, etc.)"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getCreditCardsByNetwork(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Card network", example = "VISA",
                    schema = @Schema(allowableValues = {"VISA", "MASTERCARD", "RUPAY", "AMEX", "DINERS_CLUB", "DISCOVER", "OTHER"}))
            @PathVariable Account.CardNetwork cardNetwork) {
        List<AccountResponseDTO> cards = accountService.getCreditCardsByNetwork(profileId, cardNetwork);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/profile/{profileId}/credit-cards/upcoming-due")
    @Operation(
            summary = "Get credit cards with upcoming payment dues",
            description = "Retrieve credit cards with payment due within the next N days (default 30). Useful for payment reminders."
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<AccountResponseDTO>> getCreditCardsWithUpcomingDue(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId,
            @Parameter(description = "Number of days ahead to check (default 30)", example = "30") @RequestParam(defaultValue = "30") int daysAhead) {
        List<AccountResponseDTO> cards = accountService.getCreditCardsWithUpcomingDue(profileId, daysAhead);
        return ResponseEntity.ok(cards);
    }

    @GetMapping("/profile/{profileId}/credit-cards/summary")
    @Operation(
            summary = "Get credit card summary dashboard",
            description = "Returns aggregated credit card overview: total credit limit, available limit, outstanding amount, total due, utilization percentage, and list of all active cards"
    )
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<java.util.Map<String, Object>> getCreditCardSummary(
            @Parameter(description = "Profile ID", example = "1") @PathVariable Long profileId) {
        java.util.Map<String, Object> summary = accountService.getCreditCardSummary(profileId);
        return ResponseEntity.ok(summary);
    }
}

