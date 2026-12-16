package at.jku.memconnect.article.dto;

import at.jku.memconnect.article.model.Article;
import at.jku.memconnect.category.dto.CategoryResponse;

/** One row in "Knowledge Topics": icon, title, short description. */
public record ArticleSummary(Long id, String title, String summary, String icon, CategoryResponse category) {

    public static ArticleSummary from(Article a) {
        return new ArticleSummary(a.getId(), a.getTitle(), a.getSummary(), a.getIcon(),
                CategoryResponse.from(a.getCategory()));
    }
}
