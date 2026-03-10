package com.afuturix.pfems.service;

import com.afuturix.pfems.dto.ForgotPasswordRequestDTO;
import com.afuturix.pfems.dto.PasswordResetResponseDTO;
import com.afuturix.pfems.dto.ResetPasswordRequestDTO;
import com.afuturix.pfems.dto.VerifyOtpRequestDTO;
import com.afuturix.pfems.entity.PasswordResetOtp;
import com.afuturix.pfems.entity.User;
import com.afuturix.pfems.repository.PasswordResetOtpRepository;
import com.afuturix.pfems.repository.UserRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Robust Password Reset Service with OTP via Email.
 * <p>
 * Flow:
 * 1. POST /forgot-password → generates OTP, emails it, returns a reset token
 * 2. POST /verify-otp      → validates OTP against the token, marks as VERIFIED
 * 3. POST /reset-password   → accepts new password only if token is VERIFIED
 * <p>
 * Security features:
 * - 6-digit OTP with configurable expiry (default 10 min)
 * - Max verification attempts per OTP (default 5) → BLOCKED after that
 * - Rate limiting: max 5 requests per email per hour
 * - All previous pending OTPs are invalidated on new request
 * - OTP token is UUID-based (not guessable)
 * - Expired OTPs are cleaned up by a scheduled job
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    private final UserRepository userRepository;
    private final PasswordResetOtpRepository otpRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${finance.password-reset.otp-expiry-minutes:10}")
    private int otpExpiryMinutes;

    @Value("${finance.password-reset.max-attempts:5}")
    private int maxOtpAttempts;

    @Value("${finance.password-reset.rate-limit-per-hour:5}")
    private int rateLimitPerHour;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    // ─── Step 1: Forgot Password ─────────────────────────────────────────

    @Transactional
    public PasswordResetResponseDTO forgotPassword(ForgotPasswordRequestDTO request, String ipAddress) {
        String email = request.getEmail().trim().toLowerCase();
        log.info("Password reset requested for email: {}", email);

        // Always return success-looking response to prevent email enumeration
        User user = userRepository.findActiveByEmail(email).orElse(null);
        if (user == null) {
            log.warn("Password reset requested for non-existent or deleted email: {}", email);
            return PasswordResetResponseDTO.builder()
                    .success(true)
                    .message("If this email is registered, you will receive a password reset OTP shortly.")
                    .expiresInSeconds((long) otpExpiryMinutes * 60)
                    .build();
        }

        // Rate limiting: max N requests per hour per user
        long recentRequests = otpRepository.countRecentRequestsByUserId(
                user.getId(), LocalDateTime.now().minusHours(1));
        if (recentRequests >= rateLimitPerHour) {
            log.warn("Rate limit exceeded for user: {} (email: {})", user.getId(), email);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Too many password reset requests. Please try again later.")
                    .build();
        }

        // Invalidate all previous pending OTPs for this user
        otpRepository.invalidateAllPendingForUser(user.getId());

        // Generate OTP and token
        String otpCode = generateOtp();
        String token = UUID.randomUUID().toString();

        PasswordResetOtp otp = PasswordResetOtp.builder()
                .user(user)
                .otpCode(otpCode)
                .token(token)
                .status(PasswordResetOtp.OtpStatus.PENDING)
                .attempts(0)
                .maxAttempts(maxOtpAttempts)
                .expiresAt(LocalDateTime.now().plusMinutes(otpExpiryMinutes))
                .ipAddress(ipAddress)
                .build();

        otpRepository.save(otp);

        // Send OTP via email with retry
        try {
            sendOtpEmail(user.getEmail(), user.getUsername(), otpCode);
            log.info("OTP generated and email sent for user: {} (token: {})", user.getId(), token);
        } catch (Exception e) {
            log.error("Failed to send OTP email to {} after retries: {}", user.getEmail(), e.getMessage());
            // Still return success with token — the OTP is saved; user can request a resend
        }

        return PasswordResetResponseDTO.builder()
                .success(true)
                .message("If this email is registered, you will receive a password reset OTP shortly.")
                .token(token)
                .expiresInSeconds((long) otpExpiryMinutes * 60)
                .build();
    }

    // ─── Step 2: Verify OTP ──────────────────────────────────────────────

    @Transactional
    public PasswordResetResponseDTO verifyOtp(VerifyOtpRequestDTO request) {
        String token = request.getToken().trim();
        String otpCode = request.getOtp().trim();

        log.info("OTP verification attempt for token: {}", token);

        PasswordResetOtp otp = otpRepository.findPendingByToken(token).orElse(null);

        if (otp == null) {
            log.warn("OTP verification failed: invalid or non-pending token: {}", token);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Invalid or expired reset token. Please request a new OTP.")
                    .build();
        }

        // Check expiry
        if (otp.isExpired()) {
            otp.setStatus(PasswordResetOtp.OtpStatus.EXPIRED);
            otpRepository.save(otp);
            log.warn("OTP expired for token: {}", token);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("OTP has expired. Please request a new one.")
                    .build();
        }

        // Check max attempts
        if (otp.isMaxAttemptsReached()) {
            otp.setStatus(PasswordResetOtp.OtpStatus.BLOCKED);
            otpRepository.save(otp);
            log.warn("OTP blocked due to max attempts for token: {}", token);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Too many incorrect attempts. This OTP has been blocked. Please request a new one.")
                    .remainingAttempts(0)
                    .build();
        }

        // Increment attempt
        otp.incrementAttempts();

        // Verify OTP code
        if (!otp.getOtpCode().equals(otpCode)) {
            int remaining = otp.getMaxAttempts() - otp.getAttempts();
            otpRepository.save(otp);
            log.warn("Invalid OTP for token: {}. Remaining attempts: {}", token, remaining);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Invalid OTP. Please try again.")
                    .remainingAttempts(remaining)
                    .build();
        }

        // OTP is valid → mark as VERIFIED
        otp.setStatus(PasswordResetOtp.OtpStatus.VERIFIED);
        otp.setVerifiedAt(LocalDateTime.now());
        otpRepository.save(otp);

        log.info("OTP verified successfully for token: {}", token);

        return PasswordResetResponseDTO.builder()
                .success(true)
                .message("OTP verified successfully. You can now reset your password.")
                .token(token)
                .build();
    }

    // ─── Step 3: Reset Password ──────────────────────────────────────────

    @Transactional
    public PasswordResetResponseDTO resetPassword(ResetPasswordRequestDTO request) {
        String token = request.getToken().trim();

        log.info("Password reset attempt for token: {}", token);

        // Validate passwords match
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Passwords do not match.")
                    .build();
        }

        // Validate password strength
        String passwordError = validatePasswordStrength(request.getNewPassword());
        if (passwordError != null) {
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message(passwordError)
                    .build();
        }

        // Find VERIFIED OTP
        PasswordResetOtp otp = otpRepository.findVerifiedByToken(token).orElse(null);

        if (otp == null) {
            log.warn("Password reset failed: no verified OTP for token: {}", token);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Invalid or expired reset token. Please restart the password reset process.")
                    .build();
        }

        // Check if VERIFIED OTP has expired (additional safety: allow 15 min after verification)
        if (otp.getVerifiedAt() != null &&
                Duration.between(otp.getVerifiedAt(), LocalDateTime.now()).toMinutes() > 15) {
            otp.setStatus(PasswordResetOtp.OtpStatus.EXPIRED);
            otpRepository.save(otp);
            log.warn("Verified token expired (>15 min since verification) for token: {}", token);
            return PasswordResetResponseDTO.builder()
                    .success(false)
                    .message("Reset session has expired. Please restart the password reset process.")
                    .build();
        }

        // Update password
        User user = otp.getUser();
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Mark OTP as USED
        otp.setStatus(PasswordResetOtp.OtpStatus.USED);
        otp.setUsedAt(LocalDateTime.now());
        otpRepository.save(otp);

        // Send confirmation email
        sendPasswordChangedConfirmationEmail(user.getEmail(), user.getUsername());

        log.info("Password reset successful for user: {} (token: {})", user.getId(), token);

        return PasswordResetResponseDTO.builder()
                .success(true)
                .message("Password has been reset successfully. You can now login with your new password.")
                .build();
    }

    // ─── Email Methods ───────────────────────────────────────────────────

    private void sendOtpEmail(String toEmail, String username, String otpCode) {
        int maxRetries = 3;
        long delay = 3000;

        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                MimeMessage message = mailSender.createMimeMessage();
                MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

                helper.setFrom(fromEmail);
                helper.setTo(toEmail);
                helper.setSubject("Password Reset OTP - Personal Finance & Expense Management");
                helper.setText(generateOtpEmailHtml(username, otpCode, otpExpiryMinutes), true);

                mailSender.send(message);
                log.info("OTP email sent successfully to {} (attempt {})", toEmail, attempt);
                return;
            } catch (Exception e) {
                log.warn("Attempt {}/{} failed to send OTP email to {}: {}", attempt, maxRetries, toEmail, e.getMessage());
                if (attempt == maxRetries) {
                    throw new RuntimeException("Failed to send OTP email after " + maxRetries + " attempts", e);
                }
                try {
                    Thread.sleep(delay);
                    delay *= 2; // exponential backoff
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Email send interrupted", ie);
                }
            }
        }
    }

    private void sendPasswordChangedConfirmationEmail(String toEmail, String username) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Password Changed Successfully - Personal Finance & Expense Management");
            helper.setText(generatePasswordChangedEmailHtml(username), true);

            mailSender.send(message);
            log.info("Password change confirmation email sent to {}", toEmail);
        } catch (Exception e) {
            // Don't fail the reset if confirmation email fails
            log.error("Failed to send password change confirmation to {}: {}", toEmail, e.getMessage());
        }
    }

    // ─── Scheduled Cleanup ───────────────────────────────────────────────

    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void cleanupExpiredOtps() {
        int expired = otpRepository.expireOldOtps(LocalDateTime.now());
        if (expired > 0) {
            log.info("Cleaned up {} expired OTPs", expired);
        }
    }

    // ─── Utility Methods ─────────────────────────────────────────────────

    private String generateOtp() {
        int otp = 100000 + SECURE_RANDOM.nextInt(900000); // 6-digit OTP (100000-999999)
        return String.valueOf(otp);
    }

    private String validatePasswordStrength(String password) {
        if (password.length() < 8) {
            return "Password must be at least 8 characters long.";
        }
        if (!password.matches(".*[A-Z].*")) {
            return "Password must contain at least one uppercase letter.";
        }
        if (!password.matches(".*[a-z].*")) {
            return "Password must contain at least one lowercase letter.";
        }
        if (!password.matches(".*\\d.*")) {
            return "Password must contain at least one digit.";
        }
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            return "Password must contain at least one special character.";
        }
        return null; // Valid
    }

    private String generateOtpEmailHtml(String username, String otpCode, int expiryMinutes) {
        return String.format("""
                <html>
                <head>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px; }
                        .container { max-width: 500px; margin: 0 auto; background: white; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
                        .header { background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%); color: white; padding: 30px; text-align: center; }
                        .header h2 { margin: 0; font-size: 22px; }
                        .content { padding: 30px; text-align: center; }
                        .otp-box { background: #f8f9fa; border: 2px dashed #667eea; border-radius: 10px; padding: 20px; margin: 20px 0; }
                        .otp-code { font-size: 36px; font-weight: bold; letter-spacing: 8px; color: #333; font-family: 'Courier New', monospace; }
                        .info { color: #666; font-size: 14px; line-height: 1.6; }
                        .warning { background: #fff3cd; border: 1px solid #ffc107; border-radius: 5px; padding: 10px; margin: 15px 0; font-size: 13px; color: #856404; }
                        .footer { background: #f8f9fa; padding: 15px; text-align: center; font-size: 12px; color: #999; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h2>🔐 Password Reset Request</h2>
                        </div>
                        <div class="content">
                            <p>Hello <strong>%s</strong>,</p>
                            <p class="info">We received a request to reset your password. Use the OTP below to proceed:</p>
                            <div class="otp-box">
                                <div class="otp-code">%s</div>
                            </div>
                            <p class="info">This OTP is valid for <strong>%d minutes</strong>.</p>
                            <div class="warning">
                                ⚠️ If you did not request this password reset, please ignore this email. Your account is safe.
                            </div>
                            <p class="info">Do not share this OTP with anyone. Our team will never ask for your OTP.</p>
                        </div>
                        <div class="footer">
                            <p>Personal Finance & Expense Management System</p>
                            <p>This is an automated email. Please do not reply.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, username, otpCode, expiryMinutes);
    }

    private String generatePasswordChangedEmailHtml(String username) {
        return String.format("""
                <html>
                <head>
                    <style>
                        body { font-family: 'Segoe UI', Arial, sans-serif; background-color: #f4f4f4; margin: 0; padding: 20px; }
                        .container { max-width: 500px; margin: 0 auto; background: white; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
                        .header { background: linear-gradient(135deg, #28a745 0%%, #20c997 100%%); color: white; padding: 30px; text-align: center; }
                        .header h2 { margin: 0; font-size: 22px; }
                        .content { padding: 30px; text-align: center; }
                        .info { color: #666; font-size: 14px; line-height: 1.6; }
                        .warning { background: #f8d7da; border: 1px solid #f5c6cb; border-radius: 5px; padding: 10px; margin: 15px 0; font-size: 13px; color: #721c24; }
                        .footer { background: #f8f9fa; padding: 15px; text-align: center; font-size: 12px; color: #999; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h2>✅ Password Changed Successfully</h2>
                        </div>
                        <div class="content">
                            <p>Hello <strong>%s</strong>,</p>
                            <p class="info">Your password has been changed successfully.</p>
                            <p class="info">You can now log in with your new password.</p>
                            <div class="warning">
                                🚨 If you did not make this change, please contact support immediately and secure your account.
                            </div>
                        </div>
                        <div class="footer">
                            <p>Personal Finance & Expense Management System</p>
                            <p>This is an automated email. Please do not reply.</p>
                        </div>
                    </div>
                </body>
                </html>
                """, username);
    }
}

