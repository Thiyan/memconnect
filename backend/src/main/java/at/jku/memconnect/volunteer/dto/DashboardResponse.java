package at.jku.memconnect.volunteer.dto;

import java.math.BigDecimal;

/**
 * The stat cards on the volunteer dashboard.
 * badgesEarned stays 0 until the Gamification module fills it in.
 */
public record DashboardResponse(
        BigDecimal verifiedHours,
        BigDecimal pendingHours,
        long activeTasks,
        long upcomingEvents,
        long acceptedUpcomingEvents,
        long openSupportRequests,
        long badgesEarned) {
}
