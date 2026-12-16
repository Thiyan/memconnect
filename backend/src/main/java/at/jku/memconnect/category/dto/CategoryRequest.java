package at.jku.memconnect.category.dto;

import at.jku.memconnect.category.model.CategoryType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
        @NotNull(message = "Select a category type") CategoryType type,
        @NotBlank(message = "Enter a name") @Size(max = 100) String name,
        @Size(max = 100) String slug,
        @Size(max = 300) String description,
        @Size(max = 50) String icon,
        @Size(max = 20) String color,
        Integer sortOrder) {
}
