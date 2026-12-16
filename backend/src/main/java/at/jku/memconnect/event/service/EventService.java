package at.jku.memconnect.event.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.common.exception.BadRequestException;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.event.dto.EventRequest;
import at.jku.memconnect.event.dto.EventResponse;
import at.jku.memconnect.event.dto.EventVolunteerResponse;
import at.jku.memconnect.event.model.Event;
import at.jku.memconnect.event.model.EventStatus;
import at.jku.memconnect.event.model.EventVolunteer;
import at.jku.memconnect.event.model.EventVolunteerStatus;
import at.jku.memconnect.event.repository.EventRepository;
import at.jku.memconnect.event.repository.EventSpecifications;
import at.jku.memconnect.event.repository.EventVolunteerRepository;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EventService {

    private static final int MAX_PAGE_SIZE = 50;

    private final EventRepository eventRepository;
    private final EventVolunteerRepository volunteerRepository;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    /**
     * Events list. scope: "upcoming" (default, soonest first), "mine" (I created), "accepted" (I volunteer at).
     */
    @Transactional(readOnly = true)
    public PageResponse<EventResponse> list(String scope, String query, int page, int size) {
        Long me = currentUser.id();
        Instant now = Instant.now();
        Specification<Event> scopeSpec = switch (scope == null ? "upcoming" : scope.toLowerCase()) {
            case "mine" -> EventSpecifications.createdBy(me);
            case "accepted" -> EventSpecifications.acceptedBy(me);
            case "upcoming" -> EventSpecifications.upcoming(now);
            default -> throw new BadRequestException("scope must be upcoming, mine or accepted");
        };
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("startsAt").ascending());
        Page<Event> events = eventRepository.findAll(Specification.allOf(scopeSpec, EventSpecifications.matches(query)),
                pageable);
        return PageResponse.of(events, toResponses(events.getContent()));
    }

    @Transactional(readOnly = true)
    public EventResponse get(Long id) {
        return toResponses(List.of(find(id))).getFirst();
    }

    @Transactional
    public EventResponse create(EventRequest req) {
        Event event = new Event();
        event.setCreatedBy(currentUser.get());
        apply(event, req);
        return toResponses(List.of(eventRepository.save(event))).getFirst();
    }

    @Transactional
    public EventResponse update(Long id, EventRequest req) {
        Event event = find(id);
        requireOrganizer(event);
        if (event.getStatus() != EventStatus.UPCOMING) {
            throw new ConflictException("Only upcoming events can be edited.");
        }
        apply(event, req);
        return toResponses(List.of(eventRepository.saveAndFlush(event))).getFirst();
    }

    /** Cancels the event and tells every volunteer who accepted it. */
    @Transactional
    public EventResponse cancel(Long id) {
        Event event = find(id);
        requireOrganizer(event);
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ConflictException("This event is already cancelled.");
        }
        event.setStatus(EventStatus.CANCELLED);
        for (EventVolunteer ev : volunteerRepository.findByEventIdAndStatusNot(id, EventVolunteerStatus.CANCELLED)) {
            notificationService.notify(ev.getVolunteer(), NotificationType.EVENT,
                    "Event cancelled: " + event.getTitle(), "/events/" + id);
        }
        return toResponses(List.of(eventRepository.saveAndFlush(event))).getFirst();
    }

    /** A volunteer accepts the event ("Accept Events"). */
    @Transactional
    public EventResponse accept(Long id) {
        User me = currentUser.get();
        Event event = eventRepository.findForUpdate(id).orElseThrow(() -> new NotFoundException("Event", id));
        if (event.getStatus() != EventStatus.UPCOMING || event.getStartsAt().isBefore(Instant.now())) {
            throw new ConflictException("This event is no longer open for volunteers.");
        }
        if (event.getVolunteersNeeded() == 0) {
            throw new ConflictException("This event doesn't need volunteers.");
        }
        EventVolunteer signup = volunteerRepository.findByEventIdAndVolunteerId(id, me.getId()).orElse(null);
        if (signup != null && signup.getStatus() != EventVolunteerStatus.CANCELLED) {
            throw new ConflictException("You have already accepted this event.");
        }
        long accepted = volunteerRepository.countByEventIdAndStatusNot(id, EventVolunteerStatus.CANCELLED);
        if (accepted >= event.getVolunteersNeeded()) {
            throw new ConflictException("All volunteer spots for this event are taken.");
        }
        if (signup == null) {
            signup = new EventVolunteer();
            signup.setEvent(event);
            signup.setVolunteer(me);
        }
        signup.setStatus(EventVolunteerStatus.ACCEPTED);
        volunteerRepository.saveAndFlush(signup);

        notificationService.notify(event.getCreatedBy(), NotificationType.EVENT,
                me.getDisplayName() + " will volunteer at " + event.getTitle(), "/events/" + id);
        return get(id);
    }

    /** The volunteer withdraws from an event they accepted. */
    @Transactional
    public EventResponse withdraw(Long id) {
        Long me = currentUser.id();
        EventVolunteer signup = volunteerRepository.findByEventIdAndVolunteerId(id, me)
                .filter(s -> s.getStatus() == EventVolunteerStatus.ACCEPTED)
                .orElseThrow(() -> new ConflictException("You haven't accepted this event."));
        signup.setStatus(EventVolunteerStatus.CANCELLED);
        volunteerRepository.saveAndFlush(signup);
        return get(id);
    }

    /** Volunteers on the event, for the organizer and admins. */
    @Transactional(readOnly = true)
    public List<EventVolunteerResponse> volunteers(Long id) {
        Event event = find(id);
        requireOrganizer(event);
        return volunteerRepository.findByEventIdAndStatusNot(id, EventVolunteerStatus.CANCELLED).stream()
                .map(ev -> new EventVolunteerResponse(UserSummary.from(ev.getVolunteer()), ev.getStatus(),
                        ev.getCreatedAt()))
                .toList();
    }

    // ---------- helpers ----------

    private Event find(Long id) {
        return eventRepository.findWithCreatorById(id).orElseThrow(() -> new NotFoundException("Event", id));
    }

    private boolean isOrganizer(Event event) {
        return currentUser.isAdmin() || event.getCreatedBy().getId().equals(currentUser.id());
    }

    private void requireOrganizer(Event event) {
        if (!isOrganizer(event)) {
            throw new AccessDeniedException("Only the organizer can change this event");
        }
    }

    private void apply(Event e, EventRequest req) {
        e.setTitle(req.title().trim());
        e.setDetails(req.details().trim());
        e.setStartsAt(req.startsAt());
        e.setLocation(req.location().trim());
        e.setContactInfo(req.contactInfo().trim());
        e.setAttachmentUrl(StringUtils.hasText(req.attachmentUrl()) ? req.attachmentUrl().trim() : null);
        e.setVolunteersNeeded(req.volunteersNeeded() == null ? 0 : req.volunteersNeeded());
    }

    private List<EventResponse> toResponses(List<Event> events) {
        if (events.isEmpty()) {
            return List.of();
        }
        List<Long> ids = events.stream().map(Event::getId).toList();
        Map<Long, Long> counts = volunteerRepository.countActiveByEventIds(ids).stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
        Long me = currentUser.id();
        Set<Long> mine = new HashSet<>(volunteerRepository.findActiveEventIdsOfVolunteer(me, ids));
        boolean admin = currentUser.isAdmin();
        return events.stream().map(e -> {
            long accepted = counts.getOrDefault(e.getId(), 0L);
            Integer spotsLeft = e.getVolunteersNeeded() == 0 ? null
                    : (int) Math.max(0, e.getVolunteersNeeded() - accepted);
            boolean canEdit = e.getStatus() == EventStatus.UPCOMING
                    && (admin || e.getCreatedBy().getId().equals(me));
            return new EventResponse(e.getId(), e.getTitle(), e.getDetails(), e.getStartsAt(), e.getLocation(),
                    e.getContactInfo(), e.getAttachmentUrl(), e.getVolunteersNeeded(), accepted, spotsLeft,
                    e.getStatus(), UserSummary.from(e.getCreatedBy()), mine.contains(e.getId()), canEdit);
        }).toList();
    }
}
