package com.afuturix.pfems.dto;

import com.afuturix.pfems.entity.Transaction;
import jakarta.validation.constraints.*;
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
public class TransactionDTO {

    @NotNull(message = "Profile ID is required")
    private Long profileId;

    @NotNull(message = "Account ID is required")
    private Long accountId;

    @NotNull(message = "Transaction type is required (INCOME, EXPENSE, INVESTMENT, TAX, TRANSFER)")
    private Transaction.TransactionType transactionType;

    @NotNull(message = "Reference type is required (INCOME_RECORD, EXPENSE, INVESTMENT, STOCK_TRANSACTION, TAX_RECORD, EMI, INSURANCE)")
    private Transaction.ReferenceType referenceType;

    @DecimalMin(value = "0.0", message = "Debit amount cannot be negative")
    private BigDecimal debitAmount;

    @DecimalMin(value = "0.0", message = "Credit amount cannot be negative")
    private BigDecimal creditAmount;

    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;

    private String description;
}

