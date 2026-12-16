package at.jku.memconnect.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "Enter a valid email address") @Email(message = "Enter a valid email address") String email) {
}
