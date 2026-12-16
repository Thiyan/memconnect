package at.jku.memconnect.volunteer.service;

import java.time.Instant;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.event.repository.EventRepository;
import at.jku.memconnect.event.repository.EventSpecifications;
import at.jku.memconnect.volunteer.dto.DashboardResponse;
import at.jku.memconnect.volunteer.model.HoursStatus;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;
import at.jku.memconnect.volunteer.repository.SupportRequestRepository;
import at.jku.memconnect.volunteer.repository.VolunteerHoursRepository;
import lombok.RequiredArgsConstructor;

/** Numbers for the four stat cards ("Verified hours", "Active tasks", "Upcoming events", "Badges earned"). */
@Service
@RequiredArgsConstructor
public class VolunteerDashboardService {

    private final VolunteerHoursRepository hoursRepository;
    private final SupportRequestRepository supportRequestRepository;
    private final EventRepository eventRepository;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public DashboardResponse forCurrentUser() {
        Long me = currentUser.id();
        Instant now = Instant.now();
        return new DashboardResponse(
                hoursRepository.sumHours(me, HoursStatus.VERIFIED),
                hoursRepository.sumHours(me, HoursStatus.PENDING),
                supportRequestRepository.countByVolunteerIdAndStatus(me, SupportRequestStatus.ASSIGNED),
                eventRepository.count(EventSpecifications.upcoming(now)),
                eventRepository.count(Specification.allOf(EventSpecifications.upcoming(now),
                        EventSpecifications.acceptedBy(me))),
                supportRequestRepository.countByStatus(SupportRequestStatus.OPEN),
                0); // TODO(Gamification): count user_badge rows
    }
}
