package at.jku.memconnect.article.controller;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import at.jku.memconnect.article.dto.ArticleDetail;
import at.jku.memconnect.article.dto.ArticleRequest;
import at.jku.memconnect.article.dto.ArticleSummary;
import at.jku.memconnect.article.service.ArticleService;
import at.jku.memconnect.common.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Knowledge Base", description = "Care guides and information topics")
@RestController
@RequestMapping("/api/v1/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService service;

    @Operation(summary = "Knowledge topics in reading order; search and filter by category (public)")
    @GetMapping
    public PageResponse<ArticleSummary> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return service.list(categoryId, query, page, size);
    }

    @Operation(summary = "Full article (public)")
    @GetMapping("/{id}")
    public ArticleDetail get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Create an article (admin)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleDetail create(@Valid @RequestBody ArticleRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Edit an article (admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ArticleDetail update(@PathVariable Long id, @Valid @RequestBody ArticleRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete an article (admin)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
