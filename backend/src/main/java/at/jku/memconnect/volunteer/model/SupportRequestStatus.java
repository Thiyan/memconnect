package at.jku.memconnect.volunteer.model;

/** OPEN -> ASSIGNED (a volunteer took it, now a task) -> COMPLETED; or CANCELLED by the requester. */
public enum SupportRequestStatus {
    OPEN,
    ASSIGNED,
    COMPLETED,
    CANCELLED
}
