package at.jku.memconnect.auth.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.common.exception.UnauthorizedException;
import lombok.RequiredArgsConstructor;

/**
 * The logged-in user, for any module. Inject it and call id(), role(), isAdmin() or get().
 * Example: post.setAuthor(currentUser.get());
 */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final UserRepository userRepository;

    public Long id() {
        return jwt().map(j -> Long.valueOf(j.getSubject()))
                .orElseThrow(() -> new UnauthorizedException("Please sign in to continue"));
    }

    public Role role() {
        return jwt().map(j -> Role.valueOf(j.getClaimAsString("role")))
                .orElseThrow(() -> new UnauthorizedException("Please sign in to continue"));
    }

    public boolean isAdmin() {
        return jwt().map(j -> Role.ADMIN.name().equals(j.getClaimAsString("role"))).orElse(false);
    }

    public boolean isSignedIn() {
        return jwt().isPresent();
    }

    /** Loads the full User entity (one database query). */
    public User get() {
        Long id = id();
        return userRepository.findById(id)
                .orElseThrow(() -> new UnauthorizedException("Please sign in to continue"));
    }

    private java.util.Optional<Jwt> jwt() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof Jwt jwt) {
            return java.util.Optional.of(jwt);
        }
        return java.util.Optional.empty();
    }
}
