package at.jku.memconnect.profile.dto;

import at.jku.memconnect.profile.model.AvailabilityType;

/** Profile fields collected at registration, passed from Auth to ProfileService. */
public record NewUserProfile(
        String address,
        String postalCode,
        String preferredLanguage,
        AvailabilityType availabilityType,
        String weeklyHours,
        String preferredDays) {
}
