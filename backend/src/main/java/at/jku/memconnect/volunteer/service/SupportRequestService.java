package at.jku.memconnect.volunteer.service;

import java.time.Instant;
import java.util.EnumSet;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.auth.model.Role;
import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.dto.UserSummary;
import at.jku.memconnect.common.exception.ConflictException;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.service.NotificationService;
import at.jku.memconnect.volunteer.dto.SupportRequestRequest;
import at.jku.memconnect.volunteer.dto.SupportRequestResponse;
import at.jku.memconnect.volunteer.dto.TaskStatus;
import at.jku.memconnect.volunteer.model.SupportRequest;
import at.jku.memconnect.volunteer.model.SupportRequestStatus;
import at.jku.memconnect.volunteer.repository.SupportRequestRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupportRequestService {

    private static final int MAX_PAGE_SIZE = 50;

    private final SupportRequestRepository repository;
    private final NotificationService notificationService;
    private final CurrentUser currentUser;

    // ---------- lists ----------

    /** "Shared Support Requests": open requests, soonest needed first (volunteers and admins). */
    @Transactional(readOnly = true)
    public PageResponse<SupportRequestResponse> listOpen(int page, int size) {
        requireVolunteerOrAdmin();
        Page<SupportRequest> result = repository.findByStatus(SupportRequestStatus.OPEN,
                pageable(page, size, Sort.by(Sort.Order.asc("neededAt").nullsLast(), Sort.Order.asc("createdAt"))));
        return toPage(result);
    }

    /** Requests I created. */
    @Transactional(readOnly = true)
    public PageResponse<SupportRequestResponse> listMine(int page, int size) {
        Page<SupportRequest> result = repository.findByRequesterId(currentUser.id(),
                pageable(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return toPage(result);
    }

    /** "Local Volunteer Tasks": requests I accepted (assigned or completed). */
    @Transactional(readOnly = true)
    public PageResponse<SupportRequestResponse> listMyTasks(int page, int size) {
        Page<SupportRequest> result = repository.findByVolunteerIdAndStatusIn(currentUser.id(),
                EnumSet.of(SupportRequestStatus.ASSIGNED, SupportRequestStatus.COMPLETED),
                pageable(page, size, Sort.by(Sort.Order.asc("status"), Sort.Order.asc("neededAt").nullsLast())));
        return toPage(result);
    }

    // ---------- single request ----------

    @Transactional(readOnly = true)
    public SupportRequestResponse get(Long id) {
        SupportRequest request = find(id);
        if (!canView(request)) {
            throw new NotFoundException("Support request", id);
        }
        return toResponse(request);
    }

    @Transactional
    public SupportRequestResponse create(SupportRequestRequest req) {
        SupportRequest request = new SupportRequest();
        request.setRequester(currentUser.get());
        apply(request, req);
        return toResponse(repository.save(request));
    }

    @Transactional
    public SupportRequestResponse update(Long id, SupportRequestRequest req) {
        SupportRequest request = find(id);
        requireRequesterOrAdmin(request);
        if (request.getStatus() != SupportRequestStatus.OPEN) {
            throw new ConflictException("Only open requests can be edited.");
        }
        apply(request, req);
        return toResponse(repository.saveAndFlush(request));
    }

    @Transactional
    public SupportRequestResponse cancel(Long id) {
        SupportRequest request = find(id);
        requireRequesterOrAdmin(request);
        if (request.getStatus() == SupportRequestStatus.COMPLETED || request.getStatus() == SupportRequestStatus.CANCELLED) {
            throw new ConflictException("This request can no longer be cancelled.");
        }
        if (request.getVolunteer() != null) {
            notificationService.notify(request.getVolunteer(), NotificationType.SUPPORT_REQUEST,
                    "Request cancelled: " + request.getTitle(), "/volunteer/tasks/" + id);
        }
        request.setStatus(SupportRequestStatus.CANCELLED);
        return toResponse(repository.saveAndFlush(request));
    }

    /** A volunteer takes the request; it becomes their task. */
    @Transactional
    public SupportRequestResponse accept(Long id) {
        User me = currentUser.get();
        SupportRequest request = find(id);
        if (request.getStatus() != SupportRequestStatus.OPEN) {
            throw new ConflictException("This request has already been taken.");
        }
        if (request.getRequester().getId().equals(me.getId())) {
            throw new ConflictException("You can't accept your own request.");
        }
        request.setVolunteer(me);
        request.setStatus(SupportRequestStatus.ASSIGNED);
        repository.saveAndFlush(request);
        notificationService.notify(request.getRequester(), NotificationType.SUPPORT_REQUEST,
                me.getDisplayName() + " will help with: " + request.getTitle(), "/support-requests/" + id);
        return toResponse(request);
    }

    /** The assigned volunteer hands the task back; the request is open again. */
    @Transactional
    public SupportRequestResponse release(Long id) {
        SupportRequest request = find(id);
        requireAssignedVolunteer(request);
        if (request.getStatus() != SupportRequestStatus.ASSIGNED) {
            throw new ConflictException("Only tasks in progress can be handed back.");
        }
        request.setVolunteer(null);
        request.setStatus(SupportRequestStatus.OPEN);
        repository.saveAndFlush(request);
        notificationService.notify(request.getRequester(), NotificationType.SUPPORT_REQUEST,
                "Your request is open again: " + request.getTitle(), "/support-requests/" + id);
        return toResponse(request);
    }

    /** Assigned volunteer, requester or admin marks the task as done. */
    @Transactional
    public SupportRequestResponse complete(Long id) {
        SupportRequest request = find(id);
        if (!(isAssignedVolunteer(request) || isRequester(request) || currentUser.isAdmin())) {
            throw new AccessDeniedException("Only the volunteer or the requester can complete this task");
        }
        if (request.getStatus() != SupportRequestStatus.ASSIGNED) {
            throw new ConflictException("Only tasks in progress can be completed.");
        }
        request.setStatus(SupportRequestStatus.COMPLETED);
        repository.saveAndFlush(request);
        User other = isRequester(request) ? request.getVolunteer() : request.getRequester();
        notificationService.notify(other, NotificationType.SUPPORT_REQUEST,
                "Task completed: " + request.getTitle(), "/support-requests/" + id);
        return toResponse(request);
    }

    // ---------- helpers ----------

    SupportRequest find(Long id) {
        return repository.findWithPeopleById(id).orElseThrow(() -> new NotFoundException("Support request", id));
    }

    private boolean isRequester(SupportRequest r) {
        return r.getRequester().getId().equals(currentUser.id());
    }

    private boolean isAssignedVolunteer(SupportRequest r) {
        return r.getVolunteer() != null && r.getVolunteer().getId().equals(currentUser.id());
    }

    private boolean isVolunteer() {
        return currentUser.role() == Role.VOLUNTEER;
    }

    private boolean canView(SupportRequest r) {
        return currentUser.isAdmin() || isRequester(r) || isAssignedVolunteer(r)
                || (isVolunteer() && r.getStatus() == SupportRequestStatus.OPEN);
    }

    private void requireVolunteerOrAdmin() {
        if (!isVolunteer() && !currentUser.isAdmin()) {
            throw new AccessDeniedException("Only volunteers can see shared support requests");
        }
    }

    private void requireRequesterOrAdmin(SupportRequest r) {
        if (!isRequester(r) && !currentUser.isAdmin()) {
            throw new AccessDeniedException("Only the person who asked for help can change this request");
        }
    }

    private void requireAssignedVolunteer(SupportRequest r) {
        if (!isAssignedVolunteer(r)) {
            throw new AccessDeniedException("Only the assigned volunteer can do this");
        }
    }

    private void apply(SupportRequest r, SupportRequestRequest req) {
        r.setTitle(req.title().trim());
        r.setDescription(StringUtils.hasText(req.description()) ? req.description().trim() : null);
        r.setNeededAt(req.neededAt());
        r.setLocation(StringUtils.hasText(req.location()) ? req.location().trim() : null);
    }

    private PageRequest pageable(int page, int size, Sort sort) {
        return PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE), sort);
    }

    private PageResponse<SupportRequestResponse> toPage(Page<SupportRequest> page) {
        List<SupportRequestResponse> content = page.getContent().stream().map(this::toResponse).toList();
        return PageResponse.of(page, content);
    }

    static TaskStatus taskStatus(SupportRequest r, Instant now) {
        if (r.getVolunteer() == null) {
            return null;
        }
        if (r.getStatus() == SupportRequestStatus.COMPLETED) {
            return TaskStatus.COMPLETED;
        }
        if (r.getStatus() == SupportRequestStatus.ASSIGNED && r.getNeededAt() != null && r.getNeededAt().isAfter(now)) {
            return TaskStatus.UPCOMING;
        }
        return r.getStatus() == SupportRequestStatus.ASSIGNED ? TaskStatus.PENDING : null;
    }

    private SupportRequestResponse toResponse(SupportRequest r) {
        boolean open = r.getStatus() == SupportRequestStatus.OPEN;
        boolean assigned = r.getStatus() == SupportRequestStatus.ASSIGNED;
        return new SupportRequestResponse(r.getId(), r.getTitle(), r.getDescription(), r.getNeededAt(), r.getLocation(),
                r.getStatus(), taskStatus(r, Instant.now()), UserSummary.from(r.getRequester()),
                UserSummary.from(r.getVolunteer()), r.getCreatedAt(),
                open && (isRequester(r) || currentUser.isAdmin()),
                open && isVolunteer() && !isRequester(r),
                assigned && (isAssignedVolunteer(r) || isRequester(r) || currentUser.isAdmin()));
    }
}
