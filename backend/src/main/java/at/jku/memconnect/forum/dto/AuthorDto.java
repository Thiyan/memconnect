package at.jku.memconnect.forum.dto;

import at.jku.memconnect.auth.model.User;

/** Name and initial for the avatar circle ("A", "S"). */
public record AuthorDto(Long id, String name, String initial) {

    public static AuthorDto from(User user) {
        String name = user.getDisplayName();
        String initial = name == null || name.isBlank() ? "?" : name.substring(0, 1).toUpperCase();
        return new AuthorDto(user.getId(), name, initial);
    }
}
