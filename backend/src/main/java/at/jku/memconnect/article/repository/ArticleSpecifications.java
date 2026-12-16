package at.jku.memconnect.article.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import at.jku.memconnect.article.model.Article;

/** Optional filters for the topic list; null or blank means "no filter". */
public final class ArticleSpecifications {

    private ArticleSpecifications() {
    }

    public static Specification<Article> inCategory(Long categoryId) {
        return (root, query, cb) -> categoryId == null ? null : cb.equal(root.get("category").get("id"), categoryId);
    }

    /** "Search for a topic, question or keyword": title, summary and text. */
    public static Specification<Article> matches(String keyword) {
        return (root, query, cb) -> {
            if (!StringUtils.hasText(keyword)) {
                return null;
            }
            String pattern = "%" + keyword.trim().toLowerCase(Locale.ROOT) + "%";
            return cb.or(
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("summary")), pattern),
                    cb.like(cb.lower(root.get("body")), pattern));
        };
    }
}
