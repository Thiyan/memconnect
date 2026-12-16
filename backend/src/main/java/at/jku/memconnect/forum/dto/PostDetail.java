package at.jku.memconnect.forum.dto;

import java.time.Instant;
import java.util.List;

public record PostDetail(
        Long id,
        String title,
        String body,
        CategorySummary category,
        AuthorDto author,
        String attachmentUrl,
        Instant createdAt,
        Instant updatedAt,
        boolean canEdit,
        boolean canDelete,
        List<CommentResponse> comments) {
}
