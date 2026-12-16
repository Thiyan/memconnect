package at.jku.memconnect.notification.model;

/** Matches the CHECK constraint on notification.type (V3). Add new values with a migration. */
public enum NotificationType {
    MEMBUDDY_MESSAGE,
    MEMBUDDY_REPLY,
    SUPPORT_REQUEST,
    EVENT,
    CAMPAIGN_REVIEWED,
    BADGE_EARNED,
    CONNECTION_REQUEST,
    GOAL_COMPLETED
}
