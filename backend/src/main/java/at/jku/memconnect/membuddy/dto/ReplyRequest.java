package at.jku.memconnect.membuddy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReplyRequest(@NotBlank(message = "Write a reply before sending.") @Size(max = 2000) String content) {
}
