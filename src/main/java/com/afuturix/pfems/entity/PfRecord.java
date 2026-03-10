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
@Table(name = "pf_records",
       uniqueConstraints = @UniqueConstraint(columnNames = {"profile_id", "year", "month"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PfRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
    private UserProfile profile;

    @Column(name = "year", nullable = false)
    private Integer year;

    @Column(name = "month", nullable = false)
    private Integer month; // 1=Jan, 12=Dec

    @Column(name = "employee_contribution", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal employeeContribution = BigDecimal.ZERO;

    @Column(name = "employer_contribution", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal employerContribution = BigDecimal.ZERO;

    @Column(name = "vpf_contribution", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal vpfContribution = BigDecimal.ZERO;

    @Column(name = "total_contribution", nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal totalContribution = BigDecimal.ZERO;

    @Column(name = "submitted_to_passbook", nullable = false)
    @Builder.Default
    private Boolean submittedToPassbook = false;

    @Column(name = "submission_date")
    private LocalDate submissionDate;

    @Column(name = "uan_number", length = 20)
    private String uanNumber;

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
}

