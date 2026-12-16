package at.jku.memconnect.category.service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.category.dto.CategoryRequest;
import at.jku.memconnect.category.dto.CategoryResponse;
import at.jku.memconnect.category.model.Category;
import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.repository.CategoryRepository;
import at.jku.memconnect.common.exception.BadRequestException;
import at.jku.memconnect.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository repository;

    @Transactional(readOnly = true)
    public List<CategoryResponse> list(CategoryType type) {
        List<Category> categories = type == null ? repository.findAll() : repository.findByTypeOrderBySortOrderAscNameAsc(type);
        return categories.stream()
                .sorted(Comparator.comparing(Category::getType).thenComparingInt(Category::getSortOrder)
                        .thenComparing(Category::getName))
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest req) {
        Category category = new Category();
        apply(category, req);
        return CategoryResponse.from(repository.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest req) {
        Category category = repository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
        apply(category, req);
        return CategoryResponse.from(repository.saveAndFlush(category));
    }

    /** Fails with 409 while articles, resources, posts or campaigns still use the category. */
    @Transactional
    public void delete(Long id) {
        Category category = repository.findById(id).orElseThrow(() -> new NotFoundException("Category", id));
        repository.delete(category);
        repository.flush();
    }

    /** For other modules: the category with this id, which must be of the given type. */
    @Transactional(readOnly = true)
    public Category require(Long id, CategoryType type) {
        return repository.findByIdAndType(id, type)
                .orElseThrow(() -> new BadRequestException("Select a valid category."));
    }

    private void apply(Category c, CategoryRequest req) {
        c.setType(req.type());
        c.setName(req.name().trim());
        c.setSlug(StringUtils.hasText(req.slug()) ? req.slug().trim()
                : req.name().trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", ""));
        c.setDescription(trimToNull(req.description()));
        c.setIcon(trimToNull(req.icon()));
        c.setColor(trimToNull(req.color()));
        c.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
    }

    private static String trimToNull(String v) {
        return StringUtils.hasText(v) ? v.trim() : null;
    }
}
