package at.jku.memconnect.common.dto;

import java.util.Locale;

import at.jku.memconnect.auth.model.User;

/** Name and initial for avatar circles. Never includes contact details. */
public record UserSummary(Long id, String name, String initial) {

    public static UserSummary from(User user) {
        if (user == null) {
            return null;
        }
        String name = user.getDisplayName();
        String initial = name == null || name.isBlank() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        return new UserSummary(user.getId(), name, initial);
    }
}
