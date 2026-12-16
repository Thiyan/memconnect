package at.jku.memconnect.article.dto;

import java.time.Instant;

import at.jku.memconnect.article.model.Article;
import at.jku.memconnect.category.dto.CategoryResponse;

/** "See Full Details". */
public record ArticleDetail(Long id, String title, String summary, String body, String source, String icon,
        CategoryResponse category, int sortOrder, Instant createdAt, Instant updatedAt) {

    public static ArticleDetail from(Article a) {
        return new ArticleDetail(a.getId(), a.getTitle(), a.getSummary(), a.getBody(), a.getSource(), a.getIcon(),
                CategoryResponse.from(a.getCategory()), a.getSortOrder(), a.getCreatedAt(), a.getUpdatedAt());
    }
}
