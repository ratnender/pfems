package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.IncomeRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IncomeRecordRepository extends JpaRepository<IncomeRecord, Long> {

    @Query("SELECT i FROM IncomeRecord i WHERE i.profile.id = :profileId AND i.deletedAt IS NULL ORDER BY i.transactionDate DESC")
    List<IncomeRecord> findActiveByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT i FROM IncomeRecord i WHERE i.profile.id = :profileId AND i.transactionDate BETWEEN :startDate AND :endDate AND i.deletedAt IS NULL")
    List<IncomeRecord> findByProfileIdAndDateRange(@Param("profileId") Long profileId,
                                                     @Param("startDate") LocalDate startDate,
                                                     @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(i.netAmount), 0) FROM IncomeRecord i WHERE i.profile.id = :profileId AND i.transactionDate BETWEEN :startDate AND :endDate AND i.deletedAt IS NULL")
    BigDecimal calculateTotalIncomeForPeriod(@Param("profileId") Long profileId,
                                              @Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT COALESCE(SUM(i.taxDeducted), 0) FROM IncomeRecord i WHERE i.profile.id = :profileId AND i.transactionDate BETWEEN :startDate AND :endDate AND i.deletedAt IS NULL")
    BigDecimal calculateTotalTaxDeductedForPeriod(@Param("profileId") Long profileId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);
}

