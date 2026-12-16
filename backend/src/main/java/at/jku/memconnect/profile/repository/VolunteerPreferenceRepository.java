package at.jku.memconnect.profile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.profile.model.VolunteerPreference;

public interface VolunteerPreferenceRepository extends JpaRepository<VolunteerPreference, Long> {

    Optional<VolunteerPreference> findByUserId(Long userId);
}
