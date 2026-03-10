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
@Schema(description = "PF record for monthly contribution tracking with passbook submission status")
public class PfRecordDTO {

    private Long id;

    @NotNull(message = "Profile ID is required")
    @Schema(description = "User profile ID", example = "1")
    private Long profileId;

    @NotNull(message = "Year is required")
    @Schema(description = "Calendar year", example = "2026")
    private Integer year;

    @NotNull(message = "Month is required")
    @Min(value = 1, message = "Month must be between 1 and 12")
    @Max(value = 12, message = "Month must be between 1 and 12")
    @Schema(description = "Month (1=Jan, 12=Dec)", example = "3")
    private Integer month;

    @NotNull(message = "Employee contribution is required")
    @DecimalMin(value = "0.0", message = "Employee contribution must be non-negative")
    @Schema(description = "Employee PF contribution", example = "1800.00")
    private BigDecimal employeeContribution;

    @NotNull(message = "Employer contribution is required")
    @DecimalMin(value = "0.0", message = "Employer contribution must be non-negative")
    @Schema(description = "Employer PF contribution", example = "1800.00")
    private BigDecimal employerContribution;

    @DecimalMin(value = "0.0", message = "VPF contribution must be non-negative")
    @Schema(description = "Voluntary PF contribution", example = "0.00")
    private BigDecimal vpfContribution;

    @Schema(description = "Total contribution (auto-calculated)", example = "3600.00")
    private BigDecimal totalContribution;

    @Schema(description = "Whether reflected in EPF passbook", example = "false")
    private Boolean submittedToPassbook;

    @Schema(description = "Date when appeared in passbook", example = "2026-04-20")
    private LocalDate submissionDate;

    @Schema(description = "Universal Account Number", example = "101234567890")
    private String uanNumber;

    @Schema(description = "Description/remarks", example = "March 2026 PF contribution")
    private String description;

    // ── Bulk operations ──
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Bulk create PF records for multiple months")
    public static class BulkCreateRequest {
        @NotNull private Long profileId;
        @NotNull private Integer year;
        @NotNull @Size(min = 1) private List<Integer> months;
        @NotNull private BigDecimal employeeContribution;
        @NotNull private BigDecimal employerContribution;
        private BigDecimal vpfContribution;
        private String uanNumber;
        private String description;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "Mark multiple PF records as submitted to passbook")
    public static class MarkSubmittedRequest {
        @NotNull @Size(min = 1) private List<Long> ids;
        @NotNull private LocalDate submissionDate;
    }
}

