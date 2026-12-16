package at.jku.memconnect.notification.dto;

import java.time.Instant;

import at.jku.memconnect.notification.model.Notification;
import at.jku.memconnect.notification.model.NotificationType;

public record NotificationResponse(Long id, NotificationType type, String title, String link, boolean read,
        Instant readAt, Instant createdAt) {

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getLink(), n.getReadAt() != null,
                n.getReadAt(), n.getCreatedAt());
    }
}
