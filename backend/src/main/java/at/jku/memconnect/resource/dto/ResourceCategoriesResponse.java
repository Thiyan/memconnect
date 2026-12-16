package at.jku.memconnect.resource.dto;

import java.util.List;

/** Chips for "Browse by category" plus the total ("6 resources available"). */
public record ResourceCategoriesResponse(long total, List<ResourceCategoryCount> categories) {
}
