package com.afuturix.pfems.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tax_deduction_records",
       uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "financial_year", "month"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxDeductionRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
    private UserProfile profile;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear; // e.g., "2025-26"

    @Column(name = "assessment_year", length = 10)
    private String assessmentYear; // e.g., "2026-27"

    @Column(name = "month", nullable = false)
    private Integer month; // 1=Jan, 12=Dec

    @Column(name = "quarter", length = 5)
    private String quarter; // Q1/Q2/Q3/Q4

    @Column(name = "tax_deducted", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal taxDeducted = BigDecimal.ZERO;

    @Column(name = "submitted_to_26as", nullable = false)
    @Builder.Default
    private Boolean submittedTo26as = false;

    @Column(name = "submission_date")
    private LocalDate submissionDate;

    @Column(name = "tan_of_deductor", length = 20)
    private String tanOfDeductor;

    @Column(columnDefinition = "TEXT")
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    /**
     * Derives the Indian FY quarter from the month.
     * Q1=Apr-Jun, Q2=Jul-Sep, Q3=Oct-Dec, Q4=Jan-Mar
     */
    public static String deriveQuarter(int month) {
        return switch (month) {
            case 4, 5, 6 -> "Q1";
            case 7, 8, 9 -> "Q2";
            case 10, 11, 12 -> "Q3";
            case 1, 2, 3 -> "Q4";
            default -> null;
        };
    }

    /**
     * Derives the assessment year from the financial year.
     * e.g., "2025-26" -> "2026-27"
     */
    public static String deriveAssessmentYear(String financialYear) {
        if (financialYear == null || financialYear.length() < 7) return null;
        try {
            int startYear = Integer.parseInt(financialYear.substring(0, 4));
            int endYearShort = Integer.parseInt(financialYear.substring(5));
            return (startYear + 1) + "-" + String.format("%02d", endYearShort + 1);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

