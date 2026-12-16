package at.jku.memconnect.forum.dto;

import at.jku.memconnect.category.model.Category;

public record CategorySummary(Long id, String name, String color) {

    public static CategorySummary from(Category category) {
        return category == null ? null : new CategorySummary(category.getId(), category.getName(), category.getColor());
    }
}
