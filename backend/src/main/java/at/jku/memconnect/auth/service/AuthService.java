package at.jku.memconnect.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.jku.memconnect.auth.dto.AuthResponse;
import at.jku.memconnect.auth.dto.LoginRequest;
import at.jku.memconnect.auth.dto.RegisterRequest;
import at.jku.memconnect.auth.dto.ResetPasswordRequest;
import at.jku.memconnect.auth.dto.UserResponse;
import at.jku.memconnect.auth.model.PasswordResetToken;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.PasswordResetTokenRepository;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.common.exception.BadRequestException;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.common.exception.UnauthorizedException;
import at.jku.memconnect.profile.dto.NewUserProfile;
import at.jku.memconnect.profile.service.ProfileService;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String BAD_CREDENTIALS = "The email or password is incorrect.";
    private static final String BAD_RESET_LINK = "This reset link is invalid or has expired.";

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository resetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final ProfileService profileService;
    private final Duration resetExpiration;
    private final String frontendUrl;
    private final SecureRandom random = new SecureRandom();

    public AuthService(UserRepository userRepository,
            PasswordResetTokenRepository resetTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            ProfileService profileService,
            @Value("${memconnect.password-reset.expiration}") Duration resetExpiration,
            @Value("${memconnect.frontend-url}") String frontendUrl) {
        this.userRepository = userRepository;
        this.resetTokenRepository = resetTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.profileService = profileService;
        this.resetExpiration = resetExpiration;
        this.frontendUrl = frontendUrl;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = normalize(req.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("An account with this email address already exists.");
        }

        Instant now = Instant.now();
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setDisplayName(req.fullName().trim());
        user.setPhone(req.phone().trim());
        user.setRole(req.role());
        user.setTermsAcceptedAt(now);
        user.setPrivacyAcceptedAt(now);
        user = userRepository.save(user);

        profileService.createForNewUser(user, new NewUserProfile(req.address(), req.postalCode(),
                req.preferredLanguage(), req.availabilityType(), req.weeklyHours(), req.preferredDays()));

        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(normalize(req.email()))
                .filter(u -> passwordEncoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new UnauthorizedException(BAD_CREDENTIALS));
        return toAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User", userId));
    }

    /**
     * Creates a reset token if the email belongs to an account. The caller always shows the same
     * message, so nobody can find out which emails are registered.
     * No email is sent in the prototype: the reset link is written to the log.
     *
     * @return the raw token (only used by tests), empty if no account exists
     */
    @Transactional
    public Optional<String> requestPasswordReset(String rawEmail) {
        return userRepository.findByEmail(normalize(rawEmail)).map(user -> {
            String rawToken = newRandomToken();
            PasswordResetToken token = new PasswordResetToken();
            token.setUser(user);
            token.setTokenHash(sha256(rawToken));
            token.setExpiresAt(Instant.now().plus(resetExpiration));
            resetTokenRepository.save(token);
            log.info("Password reset link for {}: {}/reset-password?token={}", user.getEmail(), frontendUrl, rawToken);
            return rawToken;
        });
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest req) {
        Instant now = Instant.now();
        PasswordResetToken token = resetTokenRepository.findByTokenHash(sha256(req.token()))
                .filter(t -> t.isUsable(now))
                .orElseThrow(() -> new BadRequestException(BAD_RESET_LINK));
        token.setUsedAt(now);
        token.getUser().setPasswordHash(passwordEncoder.encode(req.newPassword()));
    }

    private AuthResponse toAuthResponse(User user) {
        JwtService.IssuedToken token = jwtService.issue(user);
        return AuthResponse.bearer(token.value(), token.expiresAt(), UserResponse.from(user));
    }

    static String normalize(String email) {
        return email == null ? null : email.trim().toLowerCase(Locale.ROOT);
    }

    private String newRandomToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
