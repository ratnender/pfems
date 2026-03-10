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
@Table(name = "tax_records", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"profile_id", "financial_year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaxRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "user"})
    private UserProfile profile;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;

    @Column(name = "assessment_year", nullable = false, length = 10)
    private String assessmentYear;

    @Column(name = "form_26as_total", precision = 15, scale = 2)
    private BigDecimal form26asTotal;

    @Column(name = "itr_filed")
    @Builder.Default
    private Boolean itrFiled = false;

    @Column(name = "itr_filing_date")
    private LocalDate itrFilingDate;

    @Column(name = "itr_acknowledgment_number", length = 50)
    private String itrAcknowledgmentNumber;

    @Column(name = "refund_amount", precision = 15, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_received_date")
    private LocalDate refundReceivedDate;

    @Column(name = "tax_liability", precision = 15, scale = 2)
    private BigDecimal taxLiability;

    @Column(name = "transaction_date", nullable = false)
    private LocalDate transactionDate;

    @Column(name = "entry_date")
    @Builder.Default
    private LocalDate entryDate = LocalDate.now();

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

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }
}

