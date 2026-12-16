package at.jku.memconnect.profile.dto;

import at.jku.memconnect.profile.model.AvailabilityType;
import at.jku.memconnect.profile.model.VolunteerPreference;

public record VolunteerPreferencesResponse(AvailabilityType availabilityType, String weeklyHours, String preferredDays) {

    public static VolunteerPreferencesResponse from(VolunteerPreference p) {
        return p == null ? null : new VolunteerPreferencesResponse(p.getAvailabilityType(), p.getWeeklyHours(),
                p.getPreferredDays());
    }
}
