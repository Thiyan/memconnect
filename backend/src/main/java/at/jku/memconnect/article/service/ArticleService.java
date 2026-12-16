package at.jku.memconnect.article.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.article.dto.ArticleDetail;
import at.jku.memconnect.article.dto.ArticleRequest;
import at.jku.memconnect.article.dto.ArticleSummary;
import at.jku.memconnect.article.model.Article;
import at.jku.memconnect.article.repository.ArticleRepository;
import at.jku.memconnect.article.repository.ArticleSpecifications;
import at.jku.memconnect.auth.security.CurrentUser;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.service.CategoryService;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ArticleService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ArticleRepository repository;
    private final CategoryService categoryService;
    private final CurrentUser currentUser;

    @Transactional(readOnly = true)
    public PageResponse<ArticleSummary> list(Long categoryId, String query, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by("sortOrder").ascending().and(Sort.by("title")));
        Specification<Article> spec = Specification.allOf(
                ArticleSpecifications.inCategory(categoryId), ArticleSpecifications.matches(query));
        Page<Article> articles = repository.findAll(spec, pageable);
        List<ArticleSummary> content = articles.getContent().stream().map(ArticleSummary::from).toList();
        return PageResponse.of(articles, content);
    }

    @Transactional(readOnly = true)
    public ArticleDetail get(Long id) {
        return ArticleDetail.from(find(id));
    }

    @Transactional
    public ArticleDetail create(ArticleRequest req) {
        Article article = new Article();
        article.setAuthor(currentUser.get());
        apply(article, req);
        return ArticleDetail.from(repository.save(article));
    }

    @Transactional
    public ArticleDetail update(Long id, ArticleRequest req) {
        Article article = find(id);
        apply(article, req);
        return ArticleDetail.from(repository.saveAndFlush(article));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    private Article find(Long id) {
        return repository.findWithCategoryById(id).orElseThrow(() -> new NotFoundException("Article", id));
    }

    private void apply(Article a, ArticleRequest req) {
        a.setTitle(req.title().trim());
        a.setSummary(trimToNull(req.summary()));
        a.setBody(req.body().trim());
        a.setSource(trimToNull(req.source()));
        a.setIcon(trimToNull(req.icon()));
        a.setCategory(req.categoryId() == null ? null : categoryService.require(req.categoryId(), CategoryType.KNOWLEDGE));
        a.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
    }

    private static String trimToNull(String v) {
        return StringUtils.hasText(v) ? v.trim() : null;
    }
}
