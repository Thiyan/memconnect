package at.jku.memconnect.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
        @NotBlank String token,
        @NotBlank @Size(min = 8, max = 100, message = "Use at least 8 characters") String newPassword,
        @NotBlank(message = "Repeat your password") String confirmPassword) {

    @JsonIgnore
    @AssertTrue(message = "Both passwords must match")
    public boolean isPasswordConfirmed() {
        return newPassword == null || newPassword.equals(confirmPassword);
    }
}
