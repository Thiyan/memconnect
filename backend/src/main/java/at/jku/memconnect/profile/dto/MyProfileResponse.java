package at.jku.memconnect.profile.dto;

import java.time.Instant;

import at.jku.memconnect.auth.model.Role;

/** Your own account and profile, including private fields. */
public record MyProfileResponse(
        Long userId,
        String email,
        String fullName,
        String phone,
        Role role,
        String address,
        String postalCode,
        String city,
        String preferredLanguage,
        String bio,
        String avatarUrl,
        VolunteerPreferencesResponse volunteerPreferences,
        Instant memberSince) {
}
