package at.jku.memconnect.volunteer.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import at.jku.memconnect.volunteer.model.SupportRequest;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;

public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Optional<SupportRequest> findWithPeopleById(Long id);

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Page<SupportRequest> findByStatus(SupportRequestStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Page<SupportRequest> findByRequesterId(Long requesterId, Pageable pageable);

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Page<SupportRequest> findByVolunteerIdAndStatusIn(Long volunteerId, Collection<SupportRequestStatus> statuses,
            Pageable pageable);

    long countByStatus(SupportRequestStatus status);

    long countByVolunteerIdAndStatus(Long volunteerId, SupportRequestStatus status);
}
