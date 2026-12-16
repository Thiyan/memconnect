package at.jku.memconnect.profile.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.profile.dto.MyProfileResponse;
import at.jku.memconnect.profile.dto.PublicProfileResponse;
import at.jku.memconnect.profile.dto.UpdateProfileRequest;
import at.jku.memconnect.profile.dto.VolunteerPreferencesRequest;
import at.jku.memconnect.profile.dto.VolunteerPreferencesResponse;
import at.jku.memconnect.profile.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Profiles", description = "Your profile, volunteering preferences and other members' public profiles")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService service;

    @Operation(summary = "Your account and profile")
    @GetMapping("/profile/me")
    public MyProfileResponse getMine() {
        return service.getMine();
    }

    @Operation(summary = "Edit your profile")
    @PutMapping("/profile/me")
    public MyProfileResponse updateMine(@Valid @RequestBody UpdateProfileRequest request) {
        return service.updateMine(request);
    }

    @Operation(summary = "Edit your volunteering preferences (volunteers only)")
    @PutMapping("/profile/me/volunteer-preferences")
    public VolunteerPreferencesResponse updateVolunteerPreferences(@Valid @RequestBody VolunteerPreferencesRequest request) {
        return service.updateVolunteerPreferences(request);
    }

    @Operation(summary = "Another member's public profile (no contact details)")
    @GetMapping("/profiles/{userId}")
    public PublicProfileResponse getPublic(@PathVariable Long userId) {
        return service.getPublic(userId);
    }
}
