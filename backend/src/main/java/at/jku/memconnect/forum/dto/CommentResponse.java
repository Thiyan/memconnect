package at.jku.memconnect.forum.dto;

import java.time.Instant;

public record CommentResponse(Long id, Long postId, AuthorDto author, String body, Instant createdAt,
        boolean canDelete) {
}
