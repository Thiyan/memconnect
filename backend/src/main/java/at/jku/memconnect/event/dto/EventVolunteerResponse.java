package at.jku.memconnect.event.dto;

import java.time.Instant;

import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.event.model.EventVolunteerStatus;

/** A volunteer on an event (visible to the organizer and admins). */
public record EventVolunteerResponse(UserSummary volunteer, EventVolunteerStatus status, Instant acceptedAt) {
}
