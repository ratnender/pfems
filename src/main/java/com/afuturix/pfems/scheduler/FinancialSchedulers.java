package com.afuturix.pfems.scheduler;

import com.afuturix.pfems.entity.SchedulerAudit;
import com.afuturix.pfems.repository.SchedulerAuditRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import com.afuturix.pfems.service.EmailService;
import com.afuturix.pfems.service.RetroactiveChangeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Financial Schedulers with Zero-Loss Recovery
 * ShedLock ensures only one instance runs at a time in distributed environment
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FinancialSchedulers {

    private final EmailService emailService;
    private final RetroactiveChangeService retroactiveChangeService;
    private final SchedulerAuditRepository schedulerAuditRepository;
    private final UserProfileRepository userProfileRepository;

    @Value("${finance.scheduler.recovery.enabled:true}")
    private boolean recoveryEnabled;

    @Value("${finance.scheduler.recovery.lookback-days:90}")
    private int lookbackDays;

    @Value("${finance.scheduler.recovery.run-on-startup:true}")
    private boolean runOnStartup;

    /**
     * Monthly Report Scheduler - Runs on 1st of every month at 9 AM
     */
    @Scheduled(cron = "0 0 9 1 * ?")
    @SchedulerLock(name = "monthlyReportScheduler", lockAtMostFor = "9m", lockAtLeastFor = "1m")
    public void sendMonthlyReports() {
        String jobName = "monthlyReportScheduler";
        LocalDateTime scheduledTime = LocalDateTime.now();
        long startTime = System.currentTimeMillis();

        log.info("Starting monthly report scheduler");

        SchedulerAudit audit = createSchedulerAudit(jobName, scheduledTime);

        try {
            audit.setStatus(SchedulerAudit.JobStatus.RUNNING);
            audit.setExecutionTime(LocalDateTime.now());
            schedulerAuditRepository.save(audit);

            // Get previous month dates
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.minusMonths(1).withDayOfMonth(1);
            LocalDate endDate = today.withDayOfMonth(1).minusDays(1);

            // Send reports for all active profiles
            List<Long> profileIds = userProfileRepository.findAll().stream()
                    .filter(p -> !p.isDeleted())
                    .map(p -> p.getId())
                    .toList();

            for (Long profileId : profileIds) {
                try {
                    emailService.sendMonthlyReport(profileId, startDate, endDate);
                } catch (Exception e) {
                    log.error("Failed to send monthly report for profile {}", profileId, e);
                }
            }

            long duration = System.currentTimeMillis() - startTime;
            audit.setStatus(SchedulerAudit.JobStatus.COMPLETED);
            audit.setExecutionDurationMs(duration);
            schedulerAuditRepository.save(audit);

            log.info("Monthly report scheduler completed in {}ms", duration);

        } catch (Exception e) {
            log.error("Monthly report scheduler failed", e);
            audit.setStatus(SchedulerAudit.JobStatus.FAILED);
            audit.setErrorMessage(e.getMessage());
            schedulerAuditRepository.save(audit);
        }
    }

    /**
     * Email Retry Scheduler - Runs every hour
     */
    @Scheduled(cron = "0 0 * * * ?")
    @SchedulerLock(name = "emailRetryScheduler", lockAtMostFor = "9m", lockAtLeastFor = "1m")
    public void retryFailedEmails() {
        String jobName = "emailRetryScheduler";
        log.info("Starting email retry scheduler");

        SchedulerAudit audit = createSchedulerAudit(jobName, LocalDateTime.now());
        long startTime = System.currentTimeMillis();

        try {
            audit.setStatus(SchedulerAudit.JobStatus.RUNNING);
            audit.setExecutionTime(LocalDateTime.now());
            schedulerAuditRepository.save(audit);

            emailService.retryFailedEmails();

            long duration = System.currentTimeMillis() - startTime;
            audit.setStatus(SchedulerAudit.JobStatus.COMPLETED);
            audit.setExecutionDurationMs(duration);
            schedulerAuditRepository.save(audit);

        } catch (Exception e) {
            log.error("Email retry scheduler failed", e);
            audit.setStatus(SchedulerAudit.JobStatus.FAILED);
            audit.setErrorMessage(e.getMessage());
            schedulerAuditRepository.save(audit);
        }
    }

    /**
     * Recalculation Queue Processor - Runs every 15 minutes
     */
    @Scheduled(cron = "0 */15 * * * ?")
    @SchedulerLock(name = "recalculationQueueProcessor", lockAtMostFor = "14m", lockAtLeastFor = "1m")
    public void processRecalculationQueue() {
        String jobName = "recalculationQueueProcessor";
        log.info("Starting recalculation queue processor");

        SchedulerAudit audit = createSchedulerAudit(jobName, LocalDateTime.now());
        long startTime = System.currentTimeMillis();

        try {
            audit.setStatus(SchedulerAudit.JobStatus.RUNNING);
            audit.setExecutionTime(LocalDateTime.now());
            schedulerAuditRepository.save(audit);

            retroactiveChangeService.processPendingRecalculations();

            long duration = System.currentTimeMillis() - startTime;
            audit.setStatus(SchedulerAudit.JobStatus.COMPLETED);
            audit.setExecutionDurationMs(duration);
            schedulerAuditRepository.save(audit);

        } catch (Exception e) {
            log.error("Recalculation queue processor failed", e);
            audit.setStatus(SchedulerAudit.JobStatus.FAILED);
            audit.setErrorMessage(e.getMessage());
            schedulerAuditRepository.save(audit);
        }
    }

    /**
     * Zero-Loss Recovery: Check for missed jobs on startup
     */
    @EventListener(ApplicationReadyEvent.class)
    public void recoverMissedJobs() {
        if (!recoveryEnabled || !runOnStartup) {
            log.info("Missed job recovery disabled");
            return;
        }

        log.info("Checking for missed jobs in last {} days", lookbackDays);
        LocalDateTime cutoffDate = LocalDateTime.now().minus(lookbackDays, ChronoUnit.DAYS);

        List<SchedulerAudit> missedJobs = schedulerAuditRepository.findMissedJobs(cutoffDate);

        if (missedJobs.isEmpty()) {
            log.info("No missed jobs found");
            return;
        }

        log.warn("Found {} missed jobs, recovering...", missedJobs.size());

        for (SchedulerAudit missed : missedJobs) {
            try {
                log.info("Recovering missed job: {} scheduled at {}",
                        missed.getJobName(), missed.getScheduledTime());

                // Execute the appropriate job based on job name
                switch (missed.getJobName()) {
                    case "monthlyReportScheduler":
                        sendMonthlyReports();
                        break;
                    case "emailRetryScheduler":
                        retryFailedEmails();
                        break;
                    case "recalculationQueueProcessor":
                        processRecalculationQueue();
                        break;
                    default:
                        log.warn("Unknown job type: {}", missed.getJobName());
                }

            } catch (Exception e) {
                log.error("Failed to recover missed job: {}", missed.getJobName(), e);
            }
        }

        log.info("Missed job recovery completed");
    }

    private SchedulerAudit createSchedulerAudit(String jobName, LocalDateTime scheduledTime) {
        return SchedulerAudit.builder()
                .jobName(jobName)
                .scheduledTime(scheduledTime)
                .status(SchedulerAudit.JobStatus.SCHEDULED)
                .build();
    }
}

