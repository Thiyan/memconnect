package at.jku.memconnect.forum.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank(message = "Write a reply before sending.") @Size(max = 5000) String body) {
}
