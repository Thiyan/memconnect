package at.jku.memconnect.resource.dto;

/** A category chip ("Healthcare", "Emergency", ...) with its number of resources. */
public record ResourceCategoryCount(Long id, String name, String slug, String icon, String color, long count) {
}
