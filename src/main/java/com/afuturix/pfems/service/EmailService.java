package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.MonthlySummaryDTO;
import com.afuturix.pfems.entity.EmailLog;
import com.afuturix.pfems.repository.EmailLogRepository;
import com.afuturix.pfems.repository.UserProfileRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Email Service with Retry Mechanism and Delta Detection
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailLogRepository emailLogRepository;
    private final UserProfileRepository userProfileRepository;
    private final FinancialCalculationService financialCalculationService;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${finance.email.retry.max-attempts:3}")
    private int maxRetryAttempts;

    /**
     * Send monthly financial report with delta detection
     */
    @Async
    @Transactional
    @Retryable(
        retryFor = {MessagingException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 5000, multiplier = 2)
    )
    public void sendMonthlyReport(Long profileId, LocalDate startDate, LocalDate endDate) {
        log.info("Preparing monthly report for profile {} from {} to {}", profileId, startDate, endDate);

        try {
            var profile = userProfileRepository.findById(profileId)
                    .orElseThrow(() -> new RuntimeException("Profile not found: " + profileId));

            MonthlySummaryDTO summary = financialCalculationService.calculateMonthlySummary(
                    profileId, startDate, endDate);

            String emailContent = generateMonthlyReportHtml(summary);
            String contentHash = generateHash(emailContent);
            String reportPeriod = startDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));

            // Delta Detection - Check if similar report was already sent
            var lastReport = emailLogRepository.findLastSentReport(
                    profileId, "MONTHLY_REPORT", reportPeriod);

            if (lastReport.isPresent() && lastReport.get().getContentHash().equals(contentHash)) {
                log.info("Report content unchanged for profile {} period {} - skipping email",
                        profileId, reportPeriod);
                return;
            }

            // Create email log entry
            EmailLog emailLog = EmailLog.builder()
                    .recipientEmail(profile.getUser().getEmail())
                    .profile(profile)
                    .subject("Monthly Financial Report - " + reportPeriod)
                    .emailType("MONTHLY_REPORT")
                    .reportPeriod(reportPeriod)
                    .contentHash(contentHash)
                    .status(EmailLog.EmailStatus.PENDING)
                    .build();

            emailLog = emailLogRepository.save(emailLog);

            // Send email
            sendHtmlEmail(
                    profile.getUser().getEmail(),
                    "Monthly Financial Report - " + reportPeriod,
                    emailContent
            );

            // Update email log
            emailLog.setStatus(EmailLog.EmailStatus.SENT);
            emailLog.setSentAt(LocalDateTime.now());
            emailLogRepository.save(emailLog);

            log.info("Monthly report sent successfully to {} for period {}",
                    profile.getUser().getEmail(), reportPeriod);

        } catch (Exception e) {
            log.error("Failed to send monthly report for profile {}", profileId, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Send revised statement when retroactive changes affect already-sent reports
     */
    @Async
    @Transactional
    public void sendRevisedStatementIfNeeded(Long profileId, LocalDate affectedDate) {
        log.info("Checking if revised statement needed for profile {} and date {}",
                profileId, affectedDate);

        String reportPeriod = affectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM"));
        var lastReport = emailLogRepository.findLastSentReport(profileId, "MONTHLY_REPORT", reportPeriod);

        if (lastReport.isEmpty()) {
            log.info("No previous report found for period {} - no revised statement needed", reportPeriod);
            return;
        }

        // Calculate new summary
        LocalDate startDate = affectedDate.withDayOfMonth(1);
        LocalDate endDate = affectedDate.withDayOfMonth(affectedDate.lengthOfMonth());
        MonthlySummaryDTO newSummary = financialCalculationService.calculateMonthlySummary(
                profileId, startDate, endDate);

        String newContent = generateMonthlyReportHtml(newSummary);
        String newHash = generateHash(newContent);

        if (!newHash.equals(lastReport.get().getContentHash())) {
            log.info("Data changed for period {} - sending revised statement", reportPeriod);

            var profile = userProfileRepository.findById(profileId)
                    .orElseThrow(() -> new RuntimeException("Profile not found: " + profileId));

            try {
                sendHtmlEmail(
                        profile.getUser().getEmail(),
                        "REVISED - Monthly Financial Report - " + reportPeriod,
                        "<h2 style='color: red;'>REVISED STATEMENT</h2>" + newContent
                );

                // Log the revised email
                EmailLog revisedLog = EmailLog.builder()
                        .recipientEmail(profile.getUser().getEmail())
                        .profile(profile)
                        .subject("REVISED - Monthly Financial Report - " + reportPeriod)
                        .emailType("MONTHLY_REPORT_REVISED")
                        .reportPeriod(reportPeriod)
                        .contentHash(newHash)
                        .status(EmailLog.EmailStatus.SENT)
                        .sentAt(LocalDateTime.now())
                        .build();
                emailLogRepository.save(revisedLog);

            } catch (Exception e) {
                log.error("Failed to send revised statement", e);
            }
        }
    }

    @Retryable(
        retryFor = {MessagingException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 5000, multiplier = 2)
    )
    public void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromEmail);
        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true);

        mailSender.send(message);
        log.info("Email sent successfully to {}", to);
    }

    private String generateMonthlyReportHtml(MonthlySummaryDTO summary) {
        return String.format("""
            <html>
            <head>
                <style>
                    body { font-family: Arial, sans-serif; }
                    table { border-collapse: collapse; width: 100%%; }
                    th, td { border: 1px solid #ddd; padding: 8px; text-align: left; }
                    th { background-color: #4CAF50; color: white; }
                    .positive { color: green; }
                    .negative { color: red; }
                </style>
            </head>
            <body>
                <h2>Monthly Financial Report</h2>
                <p><strong>Profile:</strong> %s</p>
                <p><strong>Period:</strong> %s to %s</p>
                
                <h3>Income Summary</h3>
                <table>
                    <tr><td>Gross Income</td><td>₹ %,.2f</td></tr>
                    <tr><td>Net Income</td><td>₹ %,.2f</td></tr>
                    <tr><td>Tax Deducted</td><td>₹ %,.2f</td></tr>
                    <tr><td>PF (Employee)</td><td>₹ %,.2f</td></tr>
                    <tr><td>PF (Employer)</td><td>₹ %,.2f</td></tr>
                    <tr><td><strong>Total PF Growth</strong></td><td><strong>₹ %,.2f</strong></td></tr>
                </table>
                
                <h3>Expense Summary</h3>
                <table>
                    <tr><td>Total Expenses</td><td>₹ %,.2f</td></tr>
                </table>
                
                <h3>Net Summary</h3>
                <table>
                    <tr><td><strong>Net Savings</strong></td><td class='%s'><strong>₹ %,.2f</strong></td></tr>
                    <tr><td><strong>Savings Rate</strong></td><td><strong>%.2f%%</strong></td></tr>
                </table>
            </body>
            </html>
            """,
            summary.getProfileName(),
            summary.getPeriodStart(),
            summary.getPeriodEnd(),
            summary.getTotalGrossIncome(),
            summary.getTotalNetIncome(),
            summary.getTotalTaxDeducted(),
            summary.getTotalPfEmployee(),
            summary.getTotalPfEmployer(),
            summary.getPfGrowth(),
            summary.getTotalExpenses(),
            summary.getNetSavings().compareTo(java.math.BigDecimal.ZERO) >= 0 ? "positive" : "negative",
            summary.getNetSavings(),
            summary.getSavingsRate()
        );
    }

    private String generateHash(String content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            log.error("Failed to generate hash", e);
            return "";
        }
    }

    /**
     * Retry failed emails (scheduled job)
     */
    @Transactional
    public void retryFailedEmails() {
        var pendingEmails = emailLogRepository.findPendingEmails(maxRetryAttempts);
        log.info("Retrying {} pending emails", pendingEmails.size());

        for (EmailLog emailLog : pendingEmails) {
            try {
                sendHtmlEmail(emailLog.getRecipientEmail(), emailLog.getSubject(),
                        "Email content from log");

                emailLog.setStatus(EmailLog.EmailStatus.SENT);
                emailLog.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                emailLog.setRetryCount(emailLog.getRetryCount() + 1);
                emailLog.setLastRetryAt(LocalDateTime.now());
                emailLog.setErrorMessage(e.getMessage());

                if (emailLog.getRetryCount() >= maxRetryAttempts) {
                    emailLog.setStatus(EmailLog.EmailStatus.FAILED);
                } else {
                    emailLog.setStatus(EmailLog.EmailStatus.RETRY);
                }
            }
            emailLogRepository.save(emailLog);
        }
    }
}

