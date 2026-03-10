package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {

    @Query("SELECT i FROM Investment i WHERE i.profile.id = :profileId AND i.deletedAt IS NULL ORDER BY i.startDate DESC")
    List<Investment> findActiveByProfileId(@Param("profileId") Long profileId);

    @Query("SELECT i FROM Investment i WHERE i.status = 'ACTIVE' AND i.maturityDate <= :date AND i.deletedAt IS NULL")
    List<Investment> findMaturedInvestments(@Param("date") LocalDate date);

    @Query("SELECT i FROM Investment i WHERE i.profile.id = :profileId AND i.status = 'ACTIVE' AND i.deletedAt IS NULL")
    List<Investment> findActiveInvestmentsByProfile(@Param("profileId") Long profileId);
}

