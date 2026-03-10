package com.afuturix.pfems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Tax deduction record for monthly TDS tracking with 26AS submission status")
public class TaxDeductionRecordDTO {

    private Long id;

    @NotNull(message = "Profile ID is required")
    @Schema(description = "User profile ID", example = "1")
    private Long profileId;

    @NotBlank(message = "Financial year is required")
    @Schema(description = "Financial year (Indian FY)", example = "2025-26")
    private String financialYear;

    @Schema(description = "Assessment year (auto-derived)", example = "2026-27")
    private String assessmentYear;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    @Schema(description = "Month (1=Jan, 12=Dec)", example = "3")
    private Integer month;

    @Schema(description = "Quarter (auto-derived: Q1=Apr-Jun, Q2=Jul-Sep, Q3=Oct-Dec, Q4=Jan-Mar)", example = "Q4")
    private String quarter;

    @NotNull(message = "Tax deducted amount is required")
    @DecimalMin(value = "0.0", message = "Tax deducted must be non-negative")
    @Schema(description = "TDS amount deducted", example = "15000.00")
    private BigDecimal taxDeducted;

    @Schema(description = "Whether reflected in Form 26AS", example = "false")
    private Boolean submittedTo26as;

    @Schema(description = "Date when appeared in 26AS", example = "2026-04-15")
    private LocalDate submissionDate;

    @Schema(description = "TAN of the deductor/employer", example = "DELH12345A")
    private String tanOfDeductor;

    @Schema(description = "Description/remarks", example = "March 2026 salary TDS")
    private String description;

    // ── Bulk operations ──
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Bulk create tax deduction records for multiple months")
    public static class BulkCreateRequest {
        @NotNull private Long profileId;
        @NotBlank private String financialYear;
        @NotNull @Size(min = 1) private List<Integer> months;
        @NotNull private BigDecimal taxDeducted;
        private String tanOfDeductor;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Mark multiple tax records as submitted to 26AS")
    public static class MarkSubmittedRequest {
        @NotNull @Size(min = 1) private List<Long> ids;
        @NotNull private LocalDate submissionDate;
    }
}

