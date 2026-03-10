package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.PfRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PfRecordRepository extends JpaRepository<PfRecord, Long> {

    @Query("SELECT p FROM PfRecord p WHERE p.profile.id = :profileId AND p.year = :year AND p.deletedAt IS NULL ORDER BY p.month")
    List<PfRecord> findByProfileAndYear(@Param("profileId") Long profileId, @Param("year") Integer year);

    @Query("SELECT p FROM PfRecord p WHERE p.profile.id = :profileId AND p.submittedToPassbook = false AND p.deletedAt IS NULL ORDER BY p.year, p.month")
    List<PfRecord> findPendingSubmissions(@Param("profileId") Long profileId);

    @Query("SELECT p FROM PfRecord p WHERE p.profile.id = :profileId AND p.deletedAt IS NULL ORDER BY p.year DESC, p.month DESC")
    List<PfRecord> findAllActiveByProfile(@Param("profileId") Long profileId);
}

