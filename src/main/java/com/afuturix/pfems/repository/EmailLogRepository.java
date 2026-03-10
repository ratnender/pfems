package com.afuturix.pfems.repository;

import com.afuturix.pfems.entity.EmailLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    @Query("SELECT e FROM EmailLog e WHERE e.profile.id = :profileId AND e.emailType = :emailType AND e.reportPeriod = :reportPeriod ORDER BY e.createdAt DESC")
    Optional<EmailLog> findLastSentReport(@Param("profileId") Long profileId, @Param("emailType") String emailType, @Param("reportPeriod") String reportPeriod);

    @Query("SELECT e FROM EmailLog e WHERE e.status IN ('PENDING', 'RETRY') AND e.retryCount < :maxRetries")
    List<EmailLog> findPendingEmails(@Param("maxRetries") int maxRetries);

    @Query("SELECT e FROM EmailLog e WHERE e.status = 'FAILED'")
    List<EmailLog> findFailedEmails();
}

