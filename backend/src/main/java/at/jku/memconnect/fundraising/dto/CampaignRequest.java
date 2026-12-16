package at.jku.memconnect.fundraising.dto;

import java.math.BigDecimal;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** "Request a Fund" form. */
public record CampaignRequest(
        @NotBlank(message = "Enter a short campaign title.") @Size(max = 200) String title,
        @NotBlank(message = "Enter your full name.") @Size(max = 100) String requesterName,
        @NotBlank(message = "Enter a valid email address.") @Email(message = "Enter a valid email address.")
        @Size(max = 255) String email,
        @NotNull(message = "Select a category.") Long categoryId,
        @NotNull(message = "Enter an amount greater than zero.")
        @DecimalMin(value = "0.01", message = "Enter an amount greater than zero.")
        @DecimalMax(value = "99999999.99", message = "Enter a smaller amount.")
        @Digits(integer = 8, fraction = 2, message = "Use at most two decimal places.") BigDecimal goalAmount,
        @NotBlank(message = "Describe the purpose of your campaign.") @Size(max = 5000) String description,
        @URL(message = "Enter a valid link.") @Size(max = 500) String linkUrl) {
}
