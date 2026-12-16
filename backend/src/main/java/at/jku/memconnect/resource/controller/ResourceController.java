package at.jku.memconnect.resource.controller;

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

import at.jku.memconnect.common.dto.PageResponse;
import at.jku.memconnect.resource.dto.ResourceCategoriesResponse;
import at.jku.memconnect.resource.dto.ResourceRequest;
import at.jku.memconnect.resource.dto.ResourceResponse;
import at.jku.memconnect.resource.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Tag(name = "Resource Directory", description = "Hospitals, emergency services, doctors, counselling and support")
@RestController
@RequestMapping("/api/v1/resources")
@RequiredArgsConstructor
public class ResourceController {

    private final ResourceService service;

    @Operation(summary = "Search the directory; filter by category and city/postal code; sort=relevance|name (public)")
    @GetMapping
    public PageResponse<ResourceResponse> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(required = false) String near,
            @RequestParam(defaultValue = "relevance") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        return service.list(categoryId, query, near, sort, page, size);
    }

    @Operation(summary = "Category chips with counts and the total (public)")
    @GetMapping("/categories")
    public ResourceCategoriesResponse categories() {
        return service.categories();
    }

    @Operation(summary = "One resource (public)")
    @GetMapping("/{id}")
    public ResourceResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @Operation(summary = "Add a resource (admin)")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse create(@Valid @RequestBody ResourceRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Edit a resource (admin)")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResourceResponse update(@PathVariable Long id, @Valid @RequestBody ResourceRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete a resource (admin)")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
