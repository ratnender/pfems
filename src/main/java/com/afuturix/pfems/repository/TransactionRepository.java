package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("SELECT t FROM Transaction t WHERE t.profile.id = :profileId AND t.transactionDate BETWEEN :startDate AND :endDate ORDER BY t.transactionDate DESC")
    List<Transaction> findByProfileIdAndDateRange(@Param("profileId") Long profileId,
                                                   @Param("startDate") LocalDate startDate,
                                                   @Param("endDate") LocalDate endDate);

    @Query("SELECT t FROM Transaction t WHERE t.referenceType = :referenceType AND t.referenceId = :referenceId")
    List<Transaction> findByReference(@Param("referenceType") Transaction.ReferenceType referenceType,
                                       @Param("referenceId") Long referenceId);
}

