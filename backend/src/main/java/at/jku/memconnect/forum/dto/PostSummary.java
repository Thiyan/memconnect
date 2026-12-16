package at.jku.memconnect.forum.dto;

import java.time.Instant;

/** A post in "Recent Discussions". canEdit/canDelete tell the frontend whether to show the buttons. */
public record PostSummary(
        Long id,
        String title,
        String body,
        CategorySummary category,
        AuthorDto author,
        String attachmentUrl,
        long replyCount,
        Instant createdAt,
        Instant updatedAt,
        boolean canEdit,
        boolean canDelete) {
}
