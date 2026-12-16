package at.jku.memconnect.profile.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.profile.dto.NewUserProfile;
import at.jku.memconnect.profile.model.UserProfile;
import at.jku.memconnect.profile.model.VolunteerPreference;
import at.jku.memconnect.profile.repository.UserProfileRepository;
import at.jku.memconnect.profile.repository.VolunteerPreferenceRepository;
import lombok.RequiredArgsConstructor;

/**
 * Minimal version added with Auth so registration can save profile fields.
 * Member 3 adds view/edit endpoints and the rest of the profile features.
 */
@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserProfileRepository profileRepository;
    private final VolunteerPreferenceRepository preferenceRepository;

    @Transactional
    public void createForNewUser(User user, NewUserProfile data) {
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setAddress(trimToNull(data.address()));
        profile.setPostalCode(trimToNull(data.postalCode()));
        if (StringUtils.hasText(data.preferredLanguage())) {
            profile.setPreferredLanguage(data.preferredLanguage().trim().toLowerCase());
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

    private static String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
