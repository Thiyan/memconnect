package at.jku.memconnect.fundraising.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/** Admin updates the amount raised on the external platform. */
public record RaisedAmountRequest(
        @NotNull @DecimalMin(value = "0", message = "Enter 0 or more.") @Digits(integer = 8, fraction = 2)
        BigDecimal raisedAmount) {
}
