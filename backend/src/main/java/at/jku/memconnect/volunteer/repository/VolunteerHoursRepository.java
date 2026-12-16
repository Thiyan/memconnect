package at.jku.memconnect.volunteer.repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.jku.memconnect.volunteer.model.HoursStatus;
import at.jku.memconnect.volunteer.model.VolunteerHours;

public interface VolunteerHoursRepository extends JpaRepository<VolunteerHours, Long> {

    @EntityGraph(attributePaths = {"event", "supportRequest", "volunteer"})
    List<VolunteerHours> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId);

    @EntityGraph(attributePaths = {"event", "event.createdBy", "supportRequest", "supportRequest.requester", "volunteer"})
    Optional<VolunteerHours> findWithSourceById(Long id);

    /** Pending hours this user may verify: for requests they made or events they organize. */
    @EntityGraph(attributePaths = {"event", "supportRequest", "volunteer"})
    @Query("""
            SELECT h FROM VolunteerHours h
            LEFT JOIN h.event e LEFT JOIN h.supportRequest r
            WHERE h.status = at.jku.memconnect.volunteer.model.HoursStatus.PENDING
              AND (e.createdBy.id = :userId OR r.requester.id = :userId)
            ORDER BY h.createdAt ASC
            """)
    List<VolunteerHours> findPendingForVerifier(@Param("userId") Long userId);

    @EntityGraph(attributePaths = {"event", "supportRequest", "volunteer"})
    List<VolunteerHours> findByStatusOrderByCreatedAtAsc(HoursStatus status);

    @Query("SELECT COALESCE(SUM(h.hours), 0) FROM VolunteerHours h WHERE h.volunteer.id = :volunteerId AND h.status = :status")
    BigDecimal sumHours(@Param("volunteerId") Long volunteerId, @Param("status") HoursStatus status);

    boolean existsByVolunteerIdAndEventIdAndStatusIn(Long volunteerId, Long eventId, Collection<HoursStatus> statuses);

    boolean existsByVolunteerIdAndSupportRequestIdAndStatusIn(Long volunteerId, Long supportRequestId,
            Collection<HoursStatus> statuses);
}
