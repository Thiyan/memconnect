package at.jku.memconnect.event.dto;

import java.time.Instant;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * "Create Event" form. startsAt combines the Date and Time fields, as ISO-8601 with offset,
 * e.g. "2027-06-15T10:00:00+02:00".
 */
public record EventRequest(
        @NotBlank(message = "Enter an event title.") @Size(max = 200) String title,
        @NotBlank(message = "Enter the event details.") @Size(max = 10000) String details,
        @NotNull(message = "Choose a date and time.") @Future(message = "Choose a future date and time.") Instant startsAt,
        @NotBlank(message = "Enter a location.") @Size(max = 300) String location,
        @NotBlank(message = "Enter a valid email address or phone number.")
        @Pattern(regexp = "^([^@\\s]+@[^@\\s]+\\.[^@\\s]+|[+0-9 ()/-]{6,30})$",
                message = "Enter a valid email address or phone number.")
        @Size(max = 255) String contactInfo,
        @URL(message = "Enter a valid link.") @Size(max = 500) String attachmentUrl,
        @Min(value = 0, message = "Enter 0 or more volunteers.") @Max(500) Integer volunteersNeeded) {
}
