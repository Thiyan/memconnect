package at.jku.memconnect.profile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.profile.model.UserProfile;

public interface UserProfileRepository extends JpaRepository<UserProfile, Long> {

    Optional<UserProfile> findByUserId(Long userId);
}
