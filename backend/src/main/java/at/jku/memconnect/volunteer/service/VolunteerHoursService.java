package at.jku.memconnect.volunteer.service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.event.model.Event;
import at.jku.memconnect.event.model.EventStatus;
import at.jku.memconnect.event.model.EventVolunteerStatus;
import at.jku.memconnect.event.repository.EventRepository;
import at.jku.memconnect.event.repository.EventVolunteerRepository;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import at.jku.memconnect.volunteer.dto.HoursResponse;
import at.jku.memconnect.volunteer.dto.LogHoursRequest;
import at.jku.memconnect.volunteer.model.HoursStatus;
import at.jku.memconnect.volunteer.model.SupportRequest;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;
import at.jku.memconnect.volunteer.model.VolunteerHours;
import at.jku.memconnect.volunteer.repository.SupportRequestRepository;
import at.jku.memconnect.volunteer.repository.VolunteerHoursRepository;
import lombok.RequiredArgsConstructor;

/**
 * Volunteer hours: the volunteer logs them, the event organizer or the requester (or an admin)
 * verifies them. Only VERIFIED hours count for "Verified Hours" and badges.
 */
@Service
@RequiredArgsConstructor
public class VolunteerHoursService {

    private static final EnumSet<HoursStatus> ACTIVE = EnumSet.of(HoursStatus.PENDING, HoursStatus.VERIFIED);

    private final VolunteerHoursRepository repository;
    private final EventRepository eventRepository;
    private final EventVolunteerRepository eventVolunteerRepository;
    private final SupportRequestRepository supportRequestRepository;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    @Transactional
    public HoursResponse log(LogHoursRequest req) {
        User me = currentUser.get();
        VolunteerHours hours = new VolunteerHours();
        hours.setVolunteer(me);
        hours.setHours(req.hours());

        if (req.eventId() != null) {
            Event event = eventRepository.findWithCreatorById(req.eventId())
                    .orElseThrow(() -> new NotFoundException("Event", req.eventId()));
            boolean signedUp = eventVolunteerRepository.findByEventIdAndVolunteerId(event.getId(), me.getId())
                    .filter(s -> s.getStatus() != EventVolunteerStatus.CANCELLED)
                    .isPresent();
            if (!signedUp) {
                throw new ConflictException("You can only log hours for events you accepted.");
            }
            if (event.getStatus() == EventStatus.CANCELLED || event.getStartsAt().isAfter(Instant.now())) {
                throw new ConflictException("You can log hours once the event has taken place.");
            }
            if (repository.existsByVolunteerIdAndEventIdAndStatusIn(me.getId(), event.getId(), ACTIVE)) {
                throw new ConflictException("You have already logged hours for this event.");
            }
            hours.setEvent(event);
            repository.save(hours);
            notificationService.notify(event.getCreatedBy(), NotificationType.EVENT,
                    me.getDisplayName() + " logged " + req.hours().stripTrailingZeros().toPlainString()
                            + " h for " + event.getTitle() + ". Please verify.", "/volunteer/hours/verify");
        } else {
            SupportRequest request = supportRequestRepository.findWithPeopleById(req.supportRequestId())
                    .orElseThrow(() -> new NotFoundException("Support request", req.supportRequestId()));
            if (request.getVolunteer() == null || !request.getVolunteer().getId().equals(me.getId())) {
                throw new ConflictException("You can only log hours for your own tasks.");
            }
            if (request.getStatus() != SupportRequestStatus.COMPLETED) {
                throw new ConflictException("Mark the task as completed before logging hours.");
            }
            if (repository.existsByVolunteerIdAndSupportRequestIdAndStatusIn(me.getId(), request.getId(), ACTIVE)) {
                throw new ConflictException("You have already logged hours for this task.");
            }
            hours.setSupportRequest(request);
            repository.save(hours);
            notificationService.notify(request.getRequester(), NotificationType.SUPPORT_REQUEST,
                    me.getDisplayName() + " logged " + req.hours().stripTrailingZeros().toPlainString()
                            + " h for " + request.getTitle() + ". Please verify.", "/volunteer/hours/verify");
        }
        return HoursResponse.from(hours);
    }

    @Transactional(readOnly = true)
    public List<HoursResponse> mine() {
        return repository.findByVolunteerIdOrderByCreatedAtDesc(currentUser.id()).stream()
                .map(HoursResponse::from).toList();
    }

    /** Hours waiting for my verification (admins see all pending hours). */
    @Transactional(readOnly = true)
    public List<HoursResponse> pendingForMe() {
        List<VolunteerHours> pending = currentUser.isAdmin()
                ? repository.findByStatusOrderByCreatedAtAsc(HoursStatus.PENDING)
                : repository.findPendingForVerifier(currentUser.id());
        return pending.stream().map(HoursResponse::from).toList();
    }

    @Transactional
    public HoursResponse verify(Long id) {
        VolunteerHours hours = decide(id, HoursStatus.VERIFIED);
        if (hours.getEvent() != null) {
            eventVolunteerRepository.findByEventIdAndVolunteerId(hours.getEvent().getId(), hours.getVolunteer().getId())
                    .ifPresent(s -> s.setStatus(EventVolunteerStatus.ATTENDED));
        }
        notificationService.notify(hours.getVolunteer(), typeOf(hours),
                "Your " + hours.getHours().stripTrailingZeros().toPlainString() + " h for " + titleOf(hours)
                        + " were verified. Thank you!", "/volunteer/dashboard");
        return HoursResponse.from(hours);
    }

    @Transactional
    public HoursResponse reject(Long id) {
        VolunteerHours hours = decide(id, HoursStatus.REJECTED);
        notificationService.notify(hours.getVolunteer(), typeOf(hours),
                "Your hours for " + titleOf(hours) + " were not verified.", "/volunteer/hours");
        return HoursResponse.from(hours);
    }

    private VolunteerHours decide(Long id, HoursStatus decision) {
        VolunteerHours hours = repository.findWithSourceById(id).orElseThrow(() -> new NotFoundException("Hours", id));
        Long me = currentUser.id();
        boolean verifier = currentUser.isAdmin()
                || (hours.getEvent() != null && hours.getEvent().getCreatedBy().getId().equals(me))
                || (hours.getSupportRequest() != null && hours.getSupportRequest().getRequester().getId().equals(me));
        if (!verifier || hours.getVolunteer().getId().equals(me)) {
            throw new AccessDeniedException("Only the organizer or the person who was helped can verify hours");
        }
        if (hours.getStatus() != HoursStatus.PENDING) {
            throw new ConflictException("These hours have already been " + hours.getStatus().name().toLowerCase() + ".");
        }
        hours.setStatus(decision);
        hours.setVerifiedBy(currentUser.get());
        hours.setVerifiedAt(Instant.now());
        return repository.saveAndFlush(hours);
    }

    private static NotificationType typeOf(VolunteerHours h) {
        return h.getEvent() != null ? NotificationType.EVENT : NotificationType.SUPPORT_REQUEST;
    }

    private static String titleOf(VolunteerHours h) {
        return h.getEvent() != null ? h.getEvent().getTitle() : h.getSupportRequest().getTitle();
    }
}
