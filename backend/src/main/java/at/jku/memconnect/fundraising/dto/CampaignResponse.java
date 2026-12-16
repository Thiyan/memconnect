package at.jku.memconnect.fundraising.dto;

import java.math.BigDecimal;
import java.time.Instant;

import at.jku.memconnect.category.dto.CategoryResponse;
import at.jku.memconnect.fundraising.model.CampaignStatus;

/**
 * A campaign card: "Funding target €5,000", "€2,100 raised · 42%".
 * email is only filled for the requester and admins.
 */
public record CampaignResponse(
        Long id,
        String title,
        String description,
        CategoryResponse category,
        BigDecimal goalAmount,
        BigDecimal raisedAmount,
        int progressPercent,
        String linkUrl,
        CampaignStatus status,
        String requesterName,
        String email,
        Instant createdAt,
        Instant reviewedAt,
        boolean canEdit) {
}
