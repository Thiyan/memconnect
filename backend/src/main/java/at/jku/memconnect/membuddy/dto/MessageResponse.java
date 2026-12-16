package at.jku.memconnect.membuddy.dto;

import java.time.Instant;
import java.util.List;

import at.jku.memconnect.membuddy.model.MessageStatus;

/** A MemBuddy message with its replies. The can* flags are for the logged-in viewer. */
public record MessageResponse(
        Long id,
        String content,
        MessageStatus status,
        PersonDto author,
        List<ReplyResponse> replies,
        int replyCount,
        Instant createdAt,
        Instant updatedAt,
        boolean canEdit,
        boolean canDelete,
        boolean canMarkDone,
        boolean canReply) {
}
