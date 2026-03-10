package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.TaxDeductionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaxDeductionRecordRepository extends JpaRepository<TaxDeductionRecord, Long> {

    @Query("SELECT t FROM TaxDeductionRecord t WHERE t.profile.id = :profileId AND t.financialYear = :financialYear AND t.deletedAt IS NULL ORDER BY t.month")
    List<TaxDeductionRecord> findByProfileAndFinancialYear(@Param("profileId") Long profileId, @Param("financialYear") String financialYear);

    @Query("SELECT t FROM TaxDeductionRecord t WHERE t.profile.id = :profileId AND t.submittedTo26as = false AND t.deletedAt IS NULL ORDER BY t.financialYear, t.month")
    List<TaxDeductionRecord> findPendingSubmissions(@Param("profileId") Long profileId);

    @Query("SELECT t FROM TaxDeductionRecord t WHERE t.profile.id = :profileId AND t.deletedAt IS NULL ORDER BY t.financialYear DESC, t.month DESC")
    List<TaxDeductionRecord> findAllActiveByProfile(@Param("profileId") Long profileId);
}

