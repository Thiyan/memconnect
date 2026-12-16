package at.jku.memconnect.emergency.dto;

import at.jku.memconnect.resource.model.EmergencyLevel;
import at.jku.memconnect.resource.model.Resource;

/** One card on the Emergency Contacts page: number, title, description, button style. */
public record EmergencyContactResponse(Long resourceId, String number, String title, String description,
        EmergencyLevel level) {

    public static EmergencyContactResponse from(Resource r) {
        return new EmergencyContactResponse(r.getId(), r.getPhone(), r.getName(), r.getDescription(),
                r.getEmergencyLevel() == null ? EmergencyLevel.URGENT : r.getEmergencyLevel());
    }
}
