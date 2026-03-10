package com.afuturix.pfems.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Response for password reset operations")
public class PasswordResetResponseDTO {

    @Schema(description = "Whether the operation was successful")
    private boolean success;

    @Schema(description = "Human-readable message about the operation result")
    private String message;

    @Schema(description = "Reset token (returned only in forgot-password step)")
    private String token;

    @Schema(description = "Remaining OTP attempts (returned only in verify-otp step on failure)")
    private Integer remainingAttempts;

    @Schema(description = "OTP expiry time in seconds (returned only in forgot-password step)")
    private Long expiresInSeconds;
}

