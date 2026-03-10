package com.afuturix.pfems.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to set a new password after OTP verification")
public class ResetPasswordRequestDTO {

    @NotBlank(message = "Token is required")
    @Schema(description = "Reset token received in the forgot-password response", example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890")
    private String token;

    @NotBlank(message = "New password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    @Schema(description = "New password (min 8 chars, should include uppercase, lowercase, digit, and special char)", example = "NewSecure@123")
    private String newPassword;

    @NotBlank(message = "Confirm password is required")
    @Schema(description = "Must match the new password", example = "NewSecure@123")
    private String confirmPassword;
}

