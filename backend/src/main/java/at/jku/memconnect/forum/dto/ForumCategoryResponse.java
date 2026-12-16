package at.jku.memconnect.forum.dto;

/** One entry in the "Forum Categories" sidebar. */
public record ForumCategoryResponse(Long id, String name, String slug, String color, long postCount) {
}
