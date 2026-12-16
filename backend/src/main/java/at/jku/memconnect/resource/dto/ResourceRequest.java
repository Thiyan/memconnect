package at.jku.memconnect.resource.dto;

import org.hibernate.validator.constraints.URL;

import com.fasterxml.jackson.annotation.JsonIgnore;

import at.jku.memconnect.resource.model.EmergencyLevel;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResourceRequest(
        @NotBlank(message = "Enter a name") @Size(max = 200) String name,
        Long categoryId,
        @Size(max = 1000) String description,
        @Size(max = 300) String address,
        @Size(max = 20) String postalCode,
        @Size(max = 100) String city,
        @Pattern(regexp = "^[+0-9 ()/-]{3,50}$", message = "Enter a valid phone number") String phone,
        @Email(message = "Enter a valid email address") @Size(max = 255) String email,
        @URL(message = "Enter a valid link") @Size(max = 300) String website,
        @Size(max = 300) String openingHours,
        boolean emergencyNumber,
        EmergencyLevel emergencyLevel,
        Integer sortOrder) {

    @JsonIgnore
    @AssertTrue(message = "An emergency number needs a phone number")
    public boolean isEmergencyNumberValid() {
        return !emergencyNumber || (phone != null && !phone.isBlank());
    }
}
