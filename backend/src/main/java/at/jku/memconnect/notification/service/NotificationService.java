package at.jku.memconnect.notification.service;

import java.time.Instant;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import at.jku.memconnect.auth.model.User;
import at.jku.memconnect.auth.repository.UserRepository;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.notification.dto.NotificationResponse;
import at.jku.memconnect.notification.dto.UnreadCountResponse;
import at.jku.memconnect.notification.model.Notification;
import at.jku.memconnect.notification.model.NotificationType;
import at.jku.memconnect.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;

/**
 * In-app notifications.
 * Other modules: call notify(...) inside their own @Transactional method, e.g.
 * notificationService.notify(message.getUser(), NotificationType.MEMBUDDY_REPLY,
 *         "A volunteer replied to your message", "/membuddy/" + message.getId());
 */
@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final int MAX_PAGE_SIZE = 50;
    private static final int MAX_TITLE = 200;

    private final NotificationRepository repository;
    private final UserRepository userRepository;
    private final CurrentUser currentUser;

    // ---------- for other modules ----------

    @Transactional
    public Notification notify(User recipient, NotificationType type, String title, String link) {
        Notification n = new Notification();
        n.setUser(recipient);
        n.setType(type);
        n.setTitle(title.length() > MAX_TITLE ? title.substring(0, MAX_TITLE - 1) + "…" : title);
        n.setLink(link);
        return repository.save(n);
    }

    @Transactional
    public Notification notify(Long recipientId, NotificationType type, String title, String link) {
        return notify(userRepository.getReferenceById(recipientId), type, title, link);
    }

    // ---------- for the logged-in user ----------

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> listMine(boolean unreadOnly, int page, int size) {
        Long userId = currentUser.id();
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        Page<Notification> result = unreadOnly
                ? repository.findByUserIdAndReadAtIsNull(userId, pageable)
                : repository.findByUserId(userId, pageable);
        return PageResponse.of(result, result.getContent().stream().map(NotificationResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public UnreadCountResponse unreadCount() {
        return new UnreadCountResponse(repository.countByUserIdAndReadAtIsNull(currentUser.id()));
    }

    @Transactional
    public NotificationResponse markRead(Long id) {
        Notification n = findMine(id);
        if (n.getReadAt() == null) {
            n.setReadAt(Instant.now());
        }
        return NotificationResponse.from(repository.saveAndFlush(n));
    }

    @Transactional
    public UnreadCountResponse markAllRead() {
        repository.markAllRead(currentUser.id(), Instant.now());
        return new UnreadCountResponse(0);
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(findMine(id));
    }

    /** Someone else's notification looks like it doesn't exist (404, not 403). */
    private Notification findMine(Long id) {
        return repository.findByIdAndUserId(id, currentUser.id())
                .orElseThrow(() -> new NotFoundException("Notification", id));
    }
}
