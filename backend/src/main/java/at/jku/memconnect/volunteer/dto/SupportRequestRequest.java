package at.jku.memconnect.volunteer.dto;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Ask for help, e.g. "Grocery shopping support" / "Help with weekly groceries". neededAt is optional. */
public record SupportRequestRequest(
        @NotBlank(message = "Enter what you need help with.") @Size(max = 200) String title,
        @Size(max = 1000) String description,
        Instant neededAt,
        @Size(max = 300) String location) {
}
