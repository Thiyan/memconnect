package at.jku.memconnect.article.dto;

import org.hibernate.validator.constraints.URL;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleRequest(
        @NotBlank(message = "Enter a title") @Size(max = 200) String title,
        @Size(max = 500) String summary,
        @NotBlank(message = "Enter the article text") @Size(max = 20000) String body,
        @URL(message = "Enter a valid link") @Size(max = 300) String source,
        @Size(max = 50) String icon,
        Long categoryId,
        Integer sortOrder) {
}
