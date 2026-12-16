package at.jku.memconnect.event.dto;

import java.time.Instant;

import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.event.model.EventStatus;

/**
 * An event card. spotsLeft is null when the event doesn't need volunteers.
 * acceptedByMe / canEdit are for the logged-in viewer.
 */
public record EventResponse(
        Long id,
        String title,
        String details,
        Instant startsAt,
        String location,
        String contactInfo,
        String attachmentUrl,
        int volunteersNeeded,
        long volunteersAccepted,
        Integer spotsLeft,
        EventStatus status,
        UserSummary createdBy,
        boolean acceptedByMe,
        boolean canEdit) {
}
