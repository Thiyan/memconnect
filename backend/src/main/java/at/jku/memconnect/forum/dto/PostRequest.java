package at.jku.memconnect.forum.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** "Start a Discussion or Question" form; also used for editing. */
public record PostRequest(
        @NotBlank(message = "Enter a topic or headline.") @Size(max = 200) String title,
        @NotBlank(message = "Add the topic details before posting.") @Size(max = 10000) String body,
        Long categoryId,
        @URL(message = "Enter a valid link.") @Size(max = 500) String attachmentUrl) {
}
