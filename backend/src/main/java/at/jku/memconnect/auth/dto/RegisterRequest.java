package at.jku.memconnect.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.profile.model.AvailabilityType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Body of the "Create your account" form. */
public record RegisterRequest(
        @NotBlank(message = "Enter your full name") @Size(max = 100) String fullName,
        @NotBlank(message = "Enter a valid email address") @Email(message = "Enter a valid email address")
        @Size(max = 255) String email,
        @NotBlank(message = "Enter your phone number")
        @Pattern(regexp = "^[+0-9 ()/-]{6,30}$", message = "Enter a valid phone number") String phone,
        @Size(max = 300) String address,
        @NotBlank(message = "Enter your postal code") @Size(max = 20) String postalCode,
        @Size(max = 10) String preferredLanguage,
        @NotNull(message = "Select a role") Role role,
        @NotBlank @Size(min = 8, max = 100, message = "Use at least 8 characters") String password,
        @NotBlank(message = "Repeat your password") String confirmPassword,
        // Volunteering preferences (optional, only used for volunteers)
        AvailabilityType availabilityType,
        @Size(max = 30) String weeklyHours,
        @Size(max = 500) String preferredDays,
        boolean acceptTerms,
        boolean acceptPrivacy) {

    @JsonIgnore
    @AssertTrue(message = "Both passwords must match")
    public boolean isPasswordConfirmed() {
        return password == null || password.equals(confirmPassword);
    }

    @JsonIgnore
    @AssertTrue(message = "Select a valid role")
    public boolean isRoleAllowed() {
        return role != Role.ADMIN;
    }

    @JsonIgnore
    @AssertTrue(message = "You must agree to the Terms and Conditions")
    public boolean isTermsAccepted() {
        return acceptTerms;
    }

    @JsonIgnore
    @AssertTrue(message = "You must accept the Privacy Policy")
    public boolean isPrivacyAccepted() {
        return acceptPrivacy;
    }
}
