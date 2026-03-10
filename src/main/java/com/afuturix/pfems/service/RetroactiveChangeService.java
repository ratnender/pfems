package com.afuturix.pfems.service;

import com.afuturix.pfems.entity.RecalculationQueue;
import com.afuturix.pfems.repository.RecalculationQueueRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Retroactive Change Service
 * Handles cascade updates when historical transactions are modified
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RetroactiveChangeService {

    private final RecalculationQueueRepository recalculationQueueRepository;
    private final UserProfileRepository userProfileRepository;
    private final FinancialCalculationService financialCalculationService;
    private final EmailService emailService;

    /**
     * Queue a recalculation when a transaction's date is changed
     */
    @Transactional
    public void queueRecalculation(Long profileId, String entityType, Long entityId,
                                     LocalDate originalDate, LocalDate newDate) {
        log.info("Queueing recalculation for {} {} - dates: {} -> {}",
                entityType, entityId, originalDate, newDate);

        var profile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new RuntimeException("Profile not found: " + profileId));

        RecalculationQueue queue = RecalculationQueue.builder()
                .profile(profile)
                .entityType(entityType)
                .entityId(entityId)
                .originalTransactionDate(originalDate)
                .newTransactionDate(newDate)
                .status(RecalculationQueue.RecalcStatus.PENDING)
                .build();

        recalculationQueueRepository.save(queue);

        // Determine if this should be async or sync based on date difference
        long daysDiff = Math.abs(ChronoUnit.DAYS.between(originalDate, newDate));
        if (daysDiff > 30) {
            processRecalculationAsync(queue.getId());
        } else {
            processRecalculationSync(queue.getId());
        }
    }

    @Async
    @Transactional
    public void processRecalculationAsync(Long queueId) {
        log.info("Processing recalculation asynchronously: {}", queueId);
        processRecalculation(queueId);
    }

    @Transactional
    public void processRecalculationSync(Long queueId) {
        log.info("Processing recalculation synchronously: {}", queueId);
        processRecalculation(queueId);
    }

    private void processRecalculation(Long queueId) {
        var queue = recalculationQueueRepository.findById(queueId)
                .orElseThrow(() -> new RuntimeException("Queue entry not found: " + queueId));

        try {
            queue.setStatus(RecalculationQueue.RecalcStatus.PROCESSING);
            recalculationQueueRepository.save(queue);

            // Determine earliest date that needs recalculation
            LocalDate originalDate = queue.getOriginalTransactionDate();
            LocalDate newDate = queue.getNewTransactionDate();
            LocalDate earliestDate;
            if (originalDate == null && newDate == null) {
                earliestDate = LocalDate.now();
            } else if (originalDate == null) {
                earliestDate = newDate;
            } else if (newDate == null) {
                earliestDate = originalDate;
            } else {
                earliestDate = originalDate.isBefore(newDate) ? originalDate : newDate;
            }

            // Trigger recalculation from that date
            financialCalculationService.recalculateFromDate(queue.getProfile().getId(), earliestDate);

            // Check if email notification was already sent for affected period
            // If yes, trigger "Revised Statement" email
            checkAndSendRevisedStatement(queue.getProfile().getId(), earliestDate);

            queue.setStatus(RecalculationQueue.RecalcStatus.COMPLETED);
            queue.setProcessedAt(LocalDateTime.now());
            recalculationQueueRepository.save(queue);

            log.info("Recalculation completed successfully: {}", queueId);
        } catch (Exception e) {
            log.error("Recalculation failed: {}", queueId, e);
            queue.setStatus(RecalculationQueue.RecalcStatus.FAILED);
            queue.setErrorMessage(e.getMessage());
            recalculationQueueRepository.save(queue);
        }
    }

    private void checkAndSendRevisedStatement(Long profileId, LocalDate affectedDate) {
        // Check if a report was already sent for the affected period
        // If so, trigger a revised statement email
        log.info("Checking for revised statement requirement for profile {} and date {}",
                profileId, affectedDate);

        // This would check EmailLog for sent reports and trigger revised email if needed
        emailService.sendRevisedStatementIfNeeded(profileId, affectedDate);
    }

    /**
     * Process all pending recalculations (scheduled job)
     */
    @Transactional
    public void processPendingRecalculations() {
        var pendingRecalcs = recalculationQueueRepository.findPendingRecalculations();
        log.info("Processing {} pending recalculations", pendingRecalcs.size());

        for (var recalc : pendingRecalcs) {
            try {
                processRecalculation(recalc.getId());
            } catch (Exception e) {
                log.error("Failed to process recalculation {}", recalc.getId(), e);
            }
        }
    }
}

