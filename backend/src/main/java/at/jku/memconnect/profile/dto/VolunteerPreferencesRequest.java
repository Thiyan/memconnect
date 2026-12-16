package at.jku.memconnect.profile.dto;

import at.jku.memconnect.profile.model.AvailabilityType;
import jakarta.validation.constraints.Size;

/** "Volunteering Preferences": all fields optional. */
public record VolunteerPreferencesRequest(
        AvailabilityType availabilityType,
        @Size(max = 30) String weeklyHours,
        @Size(max = 500) String preferredDays) {
}
