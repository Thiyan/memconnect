package at.jku.memconnect.event.repository;

import java.time.Instant;
import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import at.jku.memconnect.event.model.Event;
import at.jku.memconnect.event.model.EventStatus;
import at.jku.memconnect.event.model.EventVolunteer;
import at.jku.memconnect.event.model.EventVolunteerStatus;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

public final class EventSpecifications {

    private EventSpecifications() {
    }

    /** Upcoming = not cancelled/completed and starting now or later. */
    public static Specification<Event> upcoming(Instant now) {
        return (root, query, cb) -> cb.and(
                cb.equal(root.get("status"), EventStatus.UPCOMING),
                cb.greaterThanOrEqualTo(root.get("startsAt"), now));
    }

    public static Specification<Event> createdBy(Long userId) {
        return (root, query, cb) -> userId == null ? null : cb.equal(root.get("createdBy").get("id"), userId);
    }

    /** Events the volunteer has accepted (and not withdrawn from). */
    public static Specification<Event> acceptedBy(Long volunteerId) {
        return (root, query, cb) -> {
            if (volunteerId == null) {
                return null;
            }
            Subquery<Long> sub = query.subquery(Long.class);
            Root<EventVolunteer> ev = sub.from(EventVolunteer.class);
            sub.select(ev.get("event").get("id")).where(
                    cb.equal(ev.get("volunteer").get("id"), volunteerId),
                    cb.notEqual(ev.get("status"), EventVolunteerStatus.CANCELLED));
            return root.get("id").in(sub);
        };
    }

    public static Specification<Event> matches(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return null;
            }
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("details")), pattern),
                    cb.like(cb.lower(root.get("location")), pattern));
        };
    }
}
