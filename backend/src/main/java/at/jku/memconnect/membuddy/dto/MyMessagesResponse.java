package at.jku.memconnect.membuddy.dto;

import java.util.List;

import at.jku.memconnect.emergency.dto.EmergencyContactResponse;

/** "Your messages" plus the crisis numbers, so the screen can always show where to get urgent help. */
public record MyMessagesResponse(int count, List<MessageResponse> messages, List<EmergencyContactResponse> crisisContacts) {
}
