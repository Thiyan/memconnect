package at.jku.memconnect.common.dto;

import java.util.List;

import org.springframework.data.domain.Page;

/** Stable JSON for paged lists ("Showing 1-10 of 24"). */
public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> of(Page<?> page, List<T> content) {
        return new PageResponse<>(content, page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages());
    }
}
