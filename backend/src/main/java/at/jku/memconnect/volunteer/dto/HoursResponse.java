package at.jku.memconnect.volunteer.dto;

import java.math.BigDecimal;
import java.time.Instant;

import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.volunteer.model.HoursStatus;
import at.jku.memconnect.volunteer.model.VolunteerHours;

/** sourceType is EVENT or SUPPORT_REQUEST; sourceTitle is the event or task title. */
public record HoursResponse(
        Long id,
        UserSummary volunteer,
        String sourceType,
        Long sourceId,
        String sourceTitle,
        BigDecimal hours,
        HoursStatus status,
        Instant verifiedAt,
        Instant createdAt) {

    public static HoursResponse from(VolunteerHours h) {
        boolean isEvent = h.getEvent() != null;
        return new HoursResponse(h.getId(), UserSummary.from(h.getVolunteer()),
                isEvent ? "EVENT" : "SUPPORT_REQUEST",
                isEvent ? h.getEvent().getId() : h.getSupportRequest().getId(),
                isEvent ? h.getEvent().getTitle() : h.getSupportRequest().getTitle(),
                h.getHours(), h.getStatus(), h.getVerifiedAt(), h.getCreatedAt());
    }
}
