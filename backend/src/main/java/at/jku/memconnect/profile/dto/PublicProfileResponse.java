package at.jku.memconnect.profile.dto;

import java.time.Instant;

import at.jku.memconnect.auth.model.Role;

/** What other members can see. No email, phone or address. */
public record PublicProfileResponse(
        Long userId,
        String name,
        String initial,
        Role role,
        String city,
        String bio,
        String avatarUrl,
        Instant memberSince) {
}
