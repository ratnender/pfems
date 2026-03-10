package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.RecalculationQueue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RecalculationQueueRepository extends JpaRepository<RecalculationQueue, Long> {

    @Query("SELECT r FROM RecalculationQueue r WHERE r.status = 'PENDING' ORDER BY r.createdAt ASC")
    List<RecalculationQueue> findPendingRecalculations();

    @Query("SELECT r FROM RecalculationQueue r WHERE r.profile.id = :profileId AND r.status = 'PENDING'")
    List<RecalculationQueue> findPendingByProfileId(@Param("profileId") Long profileId);
}

