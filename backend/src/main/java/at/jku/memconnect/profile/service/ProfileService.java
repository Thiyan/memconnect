package at.jku.memconnect.profile.service;

import java.util.Locale;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.profile.dto.MyProfileResponse;
import at.jku.memconnect.profile.dto.NewUserProfile;
import at.jku.memconnect.profile.dto.PublicProfileResponse;
import at.jku.memconnect.profile.dto.UpdateProfileRequest;
import at.jku.memconnect.profile.dto.VolunteerPreferencesRequest;
import at.jku.memconnect.profile.dto.VolunteerPreferencesResponse;
import at.jku.memconnect.profile.model.UserProfile;
import at.jku.memconnect.profile.model.VolunteerPreference;
import at.jku.memconnect.profile.repository.UserProfileRepository;
import at.jku.memconnect.profile.repository.VolunteerPreferenceRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;
    private final VolunteerPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    /** Called by Auth at registration. */
    @Transactional
    public void createForNewUser(User user, NewUserProfile data) {
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setAddress(trimToNull(data.address()));
        profile.setPostalCode(trimToNull(data.postalCode()));
        if (StringUtils.hasText(data.preferredLanguage())) {
            profile.setPreferredLanguage(data.preferredLanguage().trim().toLowerCase(Locale.ROOT));
        }
        profileRepository.save(profile);

        boolean hasPreferences = data.availabilityType() != null
                || StringUtils.hasText(data.weeklyHours())
                || StringUtils.hasText(data.preferredDays());
        if (user.getRole() == Role.VOLUNTEER && hasPreferences) {
            VolunteerPreference preference = new VolunteerPreference();
            preference.setUser(user);
            preference.setAvailabilityType(data.availabilityType());
            preference.setWeeklyHours(trimToNull(data.weeklyHours()));
            preference.setPreferredDays(trimToNull(data.preferredDays()));
            preferenceRepository.save(preference);
        }
    }

    @Transactional
    public MyProfileResponse getMine() {
        User user = currentUser.get();
        return toMine(user, profileOf(user));
    }

    @Transactional
    public MyProfileResponse updateMine(UpdateProfileRequest req) {
        User user = currentUser.get();
        user.setDisplayName(req.fullName().trim());
        user.setPhone(req.phone().trim());

        UserProfile profile = profileOf(user);
        profile.setAddress(trimToNull(req.address()));
        profile.setPostalCode(req.postalCode().trim());
        profile.setCity(trimToNull(req.city()));
        if (StringUtils.hasText(req.preferredLanguage())) {
            profile.setPreferredLanguage(req.preferredLanguage().trim().toLowerCase(Locale.ROOT));
        }
        profile.setBio(trimToNull(req.bio()));
        profile.setAvatarUrl(trimToNull(req.avatarUrl()));
        userRepository.saveAndFlush(user);
        profileRepository.saveAndFlush(profile);
        return toMine(user, profile);
    }

    @Transactional
    public VolunteerPreferencesResponse updateVolunteerPreferences(VolunteerPreferencesRequest req) {
        User user = currentUser.get();
        if (user.getRole() != Role.VOLUNTEER) {
            throw new AccessDeniedException("Only volunteers have volunteering preferences");
        }
        VolunteerPreference preference = preferenceRepository.findByUserId(user.getId()).orElseGet(() -> {
            VolunteerPreference p = new VolunteerPreference();
            p.setUser(user);
            return p;
        });
        preference.setAvailabilityType(req.availabilityType());
        preference.setWeeklyHours(trimToNull(req.weeklyHours()));
        preference.setPreferredDays(trimToNull(req.preferredDays()));
        return VolunteerPreferencesResponse.from(preferenceRepository.save(preference));
    }

    @Transactional(readOnly = true)
    public PublicProfileResponse getPublic(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User", userId));
        UserProfile profile = profileRepository.findByUserId(userId).orElse(null);
        String name = user.getDisplayName();
        String initial = StringUtils.hasText(name) ? name.substring(0, 1).toUpperCase(Locale.ROOT) : "?";
        return new PublicProfileResponse(user.getId(), name, initial, user.getRole(),
                profile == null ? null : profile.getCity(),
                profile == null ? null : profile.getBio(),
                profile == null ? null : profile.getAvatarUrl(),
                user.getCreatedAt());
    }

    /** The user's profile; created on first use for accounts without one (e.g. the seeded admin). */
    private UserProfile profileOf(User user) {
        return profileRepository.findByUserId(user.getId()).orElseGet(() -> {
            UserProfile p = new UserProfile();
            p.setUser(user);
            return profileRepository.save(p);
        });
    }

    private MyProfileResponse toMine(User user, UserProfile profile) {
        VolunteerPreferencesResponse prefs = preferenceRepository.findByUserId(user.getId())
                .map(VolunteerPreferencesResponse::from)
                .orElse(null);
        return new MyProfileResponse(user.getId(), user.getEmail(), user.getDisplayName(), user.getPhone(),
                user.getRole(), profile.getAddress(), profile.getPostalCode(), profile.getCity(),
                profile.getPreferredLanguage(), profile.getBio(), profile.getAvatarUrl(), prefs, user.getCreatedAt());
    }

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
