package at.jku.memconnect.volunteer.dto;

/** Label on "Local Volunteer Tasks": derived from the request status and date. */
public enum TaskStatus {
    /** Accepted, no date or the date has passed, not completed yet. */
    PENDING,
    /** Accepted, the date is in the future. */
    UPCOMING,
    COMPLETED
}
