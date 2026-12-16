package at.jku.memconnect.event.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import at.jku.memconnect.event.model.EventVolunteer;
import at.jku.memconnect.event.model.EventVolunteerStatus;

public interface EventVolunteerRepository extends JpaRepository<EventVolunteer, Long> {

    Optional<EventVolunteer> findByEventIdAndVolunteerId(Long eventId, Long volunteerId);

    @EntityGraph(attributePaths = {"volunteer"})
    List<EventVolunteer> findByEventIdAndStatusNot(Long eventId, EventVolunteerStatus status);

    /** [eventId, count] of volunteers who haven't withdrawn. */
    @Query("""
            SELECT ev.event.id, COUNT(ev) FROM EventVolunteer ev
            WHERE ev.event.id IN :eventIds AND ev.status <> at.jku.memconnect.event.model.EventVolunteerStatus.CANCELLED
            GROUP BY ev.event.id
            """)
    List<Object[]> countActiveByEventIds(@Param("eventIds") Collection<Long> eventIds);

    @Query("""
            SELECT ev.event.id FROM EventVolunteer ev
            WHERE ev.volunteer.id = :volunteerId AND ev.event.id IN :eventIds
              AND ev.status <> at.jku.memconnect.event.model.EventVolunteerStatus.CANCELLED
            """)
    List<Long> findActiveEventIdsOfVolunteer(@Param("volunteerId") Long volunteerId,
            @Param("eventIds") Collection<Long> eventIds);

    long countByEventIdAndStatusNot(Long eventId, EventVolunteerStatus status);
}
