package at.jku.memconnect.membuddy.dto;

import java.util.List;

import at.jku.memconnect.emergency.dto.EmergencyContactResponse;

/** Returned after sending: the new message plus the crisis numbers. */
public record SentMessageResponse(MessageResponse message, List<EmergencyContactResponse> crisisContacts) {
}
