package at.jku.memconnect.auth.dto;

import java.time.Instant;

/** Returned by register and login. Send the token as "Authorization: Bearer <token>". */
public record AuthResponse(String token, String tokenType, Instant expiresAt, UserResponse user) {

    public static AuthResponse bearer(String token, Instant expiresAt, UserResponse user) {
        return new AuthResponse(token, "Bearer", expiresAt, user);
    }
}
