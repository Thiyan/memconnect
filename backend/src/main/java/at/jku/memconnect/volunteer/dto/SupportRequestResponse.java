package at.jku.memconnect.volunteer.dto;

import java.time.Instant;

import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;

/**
 * A support request, or a task once assigned. taskStatus is set when a volunteer is assigned.
 * canEdit/canAccept/canComplete are for the logged-in viewer.
 */
public record SupportRequestResponse(
        Long id,
        String title,
        String description,
        Instant neededAt,
        String location,
        SupportRequestStatus status,
        TaskStatus taskStatus,
        UserSummary requester,
        UserSummary volunteer,
        Instant createdAt,
        boolean canEdit,
        boolean canAccept,
        boolean canComplete) {
}
