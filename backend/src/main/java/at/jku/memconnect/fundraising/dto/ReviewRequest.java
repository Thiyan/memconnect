package at.jku.memconnect.fundraising.dto;

import jakarta.validation.constraints.Size;

/** Optional note for the requester, included in their notification. */
public record ReviewRequest(@Size(max = 150) String note) {
}
