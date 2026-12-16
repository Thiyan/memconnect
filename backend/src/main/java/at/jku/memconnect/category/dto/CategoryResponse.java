package at.jku.memconnect.category.dto;

import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;

public record CategoryResponse(Long id, CategoryType type, String name, String slug, String description,
        String icon, String color, int sortOrder) {

    public static CategoryResponse from(Category c) {
        return c == null ? null : new CategoryResponse(c.getId(), c.getType(), c.getName(), c.getSlug(),
                c.getDescription(), c.getIcon(), c.getColor(), c.getSortOrder());
    }
}
