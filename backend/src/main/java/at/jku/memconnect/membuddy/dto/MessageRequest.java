package at.jku.memconnect.membuddy.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** A typed message or one of the quick messages. */
public record MessageRequest(
        @NotBlank(message = "Type your message or choose a quick message.") @Size(max = 2000) String content) {
}
