package at.jku.memconnect.volunteer.repository;

import java.util.Collection;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.jku.memconnect.volunteer.model.SupportRequest;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;

public interface SupportRequestRepository extends JpaRepository<SupportRequest, Long> {

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Optional<SupportRequest> findWithPeopleById(Long id);

    /** Open requests: soonest needed first, flexible ones (no date) last. Pass an unsorted Pageable. */
    @EntityGraph(attributePaths = {"requester", "volunteer"})
    @Query(value = """
            SELECT r FROM SupportRequest r WHERE r.status = :status
            ORDER BY r.neededAt ASC NULLS LAST, r.createdAt ASC
            """,
            countQuery = "SELECT COUNT(r) FROM SupportRequest r WHERE r.status = :status")
    Page<SupportRequest> findByStatusSoonestFirst(@Param("status") SupportRequestStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"requester", "volunteer"})
    Page<SupportRequest> findByRequesterId(Long requesterId, Pageable pageable);

    /** A volunteer's tasks: in progress before completed, then soonest first. Pass an unsorted Pageable. */
    @EntityGraph(attributePaths = {"requester", "volunteer"})
    @Query(value = """
            SELECT r FROM SupportRequest r WHERE r.volunteer.id = :volunteerId AND r.status IN :statuses
            ORDER BY r.status ASC, r.neededAt ASC NULLS LAST, r.createdAt ASC
            """,
            countQuery = "SELECT COUNT(r) FROM SupportRequest r WHERE r.volunteer.id = :volunteerId AND r.status IN :statuses")
    Page<SupportRequest> findTasksOfVolunteer(@Param("volunteerId") Long volunteerId,
            @Param("statuses") Collection<SupportRequestStatus> statuses, Pageable pageable);

    long countByStatus(SupportRequestStatus status);

    long countByVolunteerIdAndStatus(Long volunteerId, SupportRequestStatus status);
}
