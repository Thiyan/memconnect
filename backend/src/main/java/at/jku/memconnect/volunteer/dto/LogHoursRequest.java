package at.jku.memconnect.volunteer.dto;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/** Log hours for exactly one source: an event OR a completed support request. */
public record LogHoursRequest(
        Long eventId,
        Long supportRequestId,
        @NotNull(message = "Enter the number of hours.")
        @DecimalMin(value = "0.25", message = "Enter at least 0.25 hours.")
        @DecimalMax(value = "24", message = "Enter at most 24 hours.")
        @Digits(integer = 2, fraction = 2) BigDecimal hours) {

    @JsonIgnore
    @AssertTrue(message = "Choose either an event or a task.")
    public boolean isOneSource() {
        return (eventId == null) != (supportRequestId == null);
    }
}
