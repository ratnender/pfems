package com.afuturix.pfems.dto;

import com.afuturix.pfems.entity.IncomeRecord;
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
public class IncomeRecordDTO {

    private Long id;

    @NotNull(message = "Profile ID is required")
    private Long profileId;

    private Long accountId;

    @NotNull(message = "Income type is required")
    private IncomeRecord.IncomeType incomeType;

    @NotNull(message = "Gross amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Gross amount must be positive")
    private BigDecimal grossAmount;

    @NotNull(message = "Net amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Net amount must be positive")
    private BigDecimal netAmount;

    @DecimalMin(value = "0.0", message = "PF employee must be non-negative")
    private BigDecimal pfEmployee;

    @DecimalMin(value = "0.0", message = "PF employer must be non-negative")
    private BigDecimal pfEmployer;

    @DecimalMin(value = "0.0", message = "Tax deducted must be non-negative")
    private BigDecimal taxDeducted;

    @DecimalMin(value = "0.0", message = "Other deductions must be non-negative")
    private BigDecimal otherDeductions;

    @NotNull(message = "Transaction date is required")
    @PastOrPresent(message = "Transaction date cannot be in the future")
    private LocalDate transactionDate;

    private LocalDate entryDate;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;
}

