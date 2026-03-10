package com.afuturix.pfems.controller;

import com.afuturix.pfems.dto.*;
import com.afuturix.pfems.security.JwtTokenProvider;
import com.afuturix.pfems.service.PasswordResetService;
import com.afuturix.pfems.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication, authorization, and password reset APIs")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final PasswordResetService passwordResetService;
    private final UserService userService;

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody AuthRequestDTO request) {
        log.info("Login attempt for user: {}", request.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);

        AuthResponseDTO response = userService.getAuthResponse(token, userDetails);

        log.info("Login successful for user: {}", request.getUsername());
        return ResponseEntity.ok(response);
    }

    // ─── Password Reset Endpoints ────────────────────────────────────────

    @PostMapping("/forgot-password")
    @Operation(
            summary = "Request password reset OTP",
            description = "Sends a 6-digit OTP to the registered email address. Returns a reset token to use in subsequent steps. " +
                    "Rate limited to 5 requests per hour per email. OTP expires in 10 minutes."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP sent successfully (or silently fails for unregistered emails to prevent enumeration)",
                    content = @Content(schema = @Schema(implementation = PasswordResetResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid email format")
    })
    public ResponseEntity<PasswordResetResponseDTO> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequestDTO request,
            HttpServletRequest httpRequest) {

        String ipAddress = getClientIpAddress(httpRequest);
        PasswordResetResponseDTO response = passwordResetService.forgotPassword(request, ipAddress);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-otp")
    @Operation(
            summary = "Verify password reset OTP",
            description = "Validates the 6-digit OTP against the reset token. " +
                    "Maximum 5 attempts allowed per OTP. After max attempts, the OTP is blocked and a new one must be requested."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OTP verification result",
                    content = @Content(schema = @Schema(implementation = PasswordResetResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request format")
    })
    public ResponseEntity<PasswordResetResponseDTO> verifyOtp(
            @Valid @RequestBody VerifyOtpRequestDTO request) {

        PasswordResetResponseDTO response = passwordResetService.verifyOtp(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    @Operation(
            summary = "Reset password after OTP verification",
            description = "Sets a new password using the verified reset token. " +
                    "The token must have been verified via the verify-otp endpoint. " +
                    "Password must be 8+ chars with uppercase, lowercase, digit, and special character. " +
                    "A confirmation email is sent after successful reset."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password reset result",
                    content = @Content(schema = @Schema(implementation = PasswordResetResponseDTO.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request or password validation failed")
    })
    public ResponseEntity<PasswordResetResponseDTO> resetPassword(
            @Valid @RequestBody ResetPasswordRequestDTO request) {

        PasswordResetResponseDTO response = passwordResetService.resetPassword(request);
        return ResponseEntity.ok(response);
    }

    // ─── Utility ─────────────────────────────────────────────────────────

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}

