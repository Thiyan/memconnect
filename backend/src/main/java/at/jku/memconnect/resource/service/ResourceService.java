package at.jku.memconnect.resource.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import at.jku.memconnect.category.model.CategoryType;
import at.jku.memconnect.category.repository.CategoryRepository;
import at.jku.memconnect.category.service.CategoryService;
import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.common.exception.NotFoundException;
import at.jku.memconnect.resource.dto.ResourceCategoriesResponse;
import at.jku.memconnect.resource.dto.ResourceCategoryCount;
import at.jku.memconnect.resource.dto.ResourceRequest;
import at.jku.memconnect.resource.dto.ResourceResponse;
import at.jku.memconnect.resource.model.Resource;
import at.jku.memconnect.resource.repository.ResourceRepository;
import at.jku.memconnect.resource.repository.ResourceSpecifications;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ResourceService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ResourceRepository repository;
    private final CategoryRepository categoryRepository;
    private final CategoryService categoryService;

    /** sort: "relevance" (default: curated order, then name) or "name" (A-Z). */
    @Transactional(readOnly = true)
    public PageResponse<ResourceResponse> list(Long categoryId, String query, String near, String sort,
            int page, int size) {
        Sort order = "name".equalsIgnoreCase(sort)
                ? Sort.by("name")
                : Sort.by("sortOrder").ascending().and(Sort.by("name"));
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE), order);
        Specification<Resource> spec = Specification.allOf(
                ResourceSpecifications.inCategory(categoryId),
                ResourceSpecifications.near(near),
                ResourceSpecifications.matches(query));
        Page<Resource> resources = repository.findAll(spec, pageable);
        return PageResponse.of(resources, resources.getContent().stream().map(ResourceResponse::from).toList());
    }

    @Transactional(readOnly = true)
    public ResourceCategoriesResponse categories() {
        Map<Long, Long> counts = repository.countByCategory().stream()
                .collect(Collectors.toMap(r -> (Long) r[0], r -> (Long) r[1]));
        List<ResourceCategoryCount> chips = categoryRepository.findByTypeOrderBySortOrderAscNameAsc(CategoryType.RESOURCE)
                .stream()
                .map(c -> new ResourceCategoryCount(c.getId(), c.getName(), c.getSlug(), c.getIcon(), c.getColor(),
                        counts.getOrDefault(c.getId(), 0L)))
                .toList();
        return new ResourceCategoriesResponse(repository.count(), chips);
    }

    @Transactional(readOnly = true)
    public ResourceResponse get(Long id) {
        return ResourceResponse.from(find(id));
    }

    @Transactional
    public ResourceResponse create(ResourceRequest req) {
        Resource resource = new Resource();
        apply(resource, req);
        return ResourceResponse.from(repository.save(resource));
    }

    @Transactional
    public ResourceResponse update(Long id, ResourceRequest req) {
        Resource resource = find(id);
        apply(resource, req);
        return ResourceResponse.from(repository.saveAndFlush(resource));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(find(id));
    }

    /** Used by the Emergency Contacts page. */
    @Transactional(readOnly = true)
    public List<Resource> emergencyNumbers() {
        return repository.findByEmergencyNumberTrueOrderBySortOrderAscNameAsc();
    }

    private Resource find(Long id) {
        return repository.findWithCategoryById(id).orElseThrow(() -> new NotFoundException("Resource", id));
    }

    private void apply(Resource r, ResourceRequest req) {
        r.setName(req.name().trim());
        r.setCategory(req.categoryId() == null ? null : categoryService.require(req.categoryId(), CategoryType.RESOURCE));
        r.setDescription(trimToNull(req.description()));
        r.setAddress(trimToNull(req.address()));
        r.setPostalCode(trimToNull(req.postalCode()));
        r.setCity(trimToNull(req.city()));
        r.setPhone(trimToNull(req.phone()));
        r.setEmail(trimToNull(req.email()));
        r.setWebsite(trimToNull(req.website()));
        r.setOpeningHours(trimToNull(req.openingHours()));
        r.setEmergencyNumber(req.emergencyNumber());
        r.setEmergencyLevel(req.emergencyNumber() ? req.emergencyLevel() : null);
        r.setSortOrder(req.sortOrder() == null ? 0 : req.sortOrder());
    }

    private static String trimToNull(String v) {
        return StringUtils.hasText(v) ? v.trim() : null;
    }
}
