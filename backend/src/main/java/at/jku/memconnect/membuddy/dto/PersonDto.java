package at.jku.memconnect.membuddy.dto;

import java.util.Locale;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;

/** Who wrote a message or reply: first name and initial only, never contact details. */
public record PersonDto(Long id, String firstName, String initial, Role role) {

    public static PersonDto from(User user) {
        String name = user.getDisplayName() == null ? "" : user.getDisplayName().trim();
        String first = name.isEmpty() ? "Member" : name.split("\\s+")[0];
        return new PersonDto(user.getId(), first, first.substring(0, 1).toUpperCase(Locale.ROOT), user.getRole());
    }
}
