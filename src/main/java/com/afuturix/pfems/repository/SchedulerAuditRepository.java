package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.SchedulerAudit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SchedulerAuditRepository extends JpaRepository<SchedulerAudit, Long> {

    @Query("SELECT s FROM SchedulerAudit s WHERE s.jobName = :jobName ORDER BY s.scheduledTime DESC")
    List<SchedulerAudit> findByJobNameOrderByScheduledTimeDesc(@Param("jobName") String jobName);

    @Query("SELECT s FROM SchedulerAudit s WHERE s.jobName = :jobName AND s.status = 'COMPLETED' ORDER BY s.scheduledTime DESC")
    Optional<SchedulerAudit> findLastSuccessfulRun(@Param("jobName") String jobName);

    @Query("SELECT s FROM SchedulerAudit s WHERE s.status = 'MISSED' AND s.scheduledTime >= :cutoffDate")
    List<SchedulerAudit> findMissedJobs(@Param("cutoffDate") LocalDateTime cutoffDate);
}

