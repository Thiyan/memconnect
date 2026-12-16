package at.jku.memconnect.profile.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Edit your own profile. Email, role and password are changed elsewhere. */
public record UpdateProfileRequest(
        @NotBlank(message = "Enter your full name") @Size(max = 100) String fullName,
        @NotBlank(message = "Enter your phone number")
        @Pattern(regexp = "^[+0-9 ()/-]{6,30}$", message = "Enter a valid phone number") String phone,
        @Size(max = 300) String address,
        @NotBlank(message = "Enter your postal code") @Size(max = 20) String postalCode,
        @Size(max = 100) String city,
        @Size(max = 10) String preferredLanguage,
        @Size(max = 1000) String bio,
        @URL(message = "Enter a valid link") @Size(max = 500) String avatarUrl) {
}
