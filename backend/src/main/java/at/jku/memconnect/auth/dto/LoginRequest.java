package at.jku.memconnect.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "Enter your email address") String email,
        @NotBlank(message = "Enter your password") String password) {
}
