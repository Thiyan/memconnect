package at.jku.memconnect.membuddy.dto;

import java.time.Instant;

import at.jku.memconnect.membuddy.model.MembuddyReply;

public record ReplyResponse(Long id, PersonDto responder, String content, Instant createdAt) {

    public static ReplyResponse from(MembuddyReply r) {
        return new ReplyResponse(r.getId(), PersonDto.from(r.getResponder()), r.getContent(), r.getCreatedAt());
    }
}
