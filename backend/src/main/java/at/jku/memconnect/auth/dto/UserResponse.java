package at.jku.memconnect.auth.dto;

import java.time.Instant;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;

public record UserResponse(Long id, String email, String fullName, String phone, Role role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getPhone(),
                user.getRole(), user.getCreatedAt());
    }
}
