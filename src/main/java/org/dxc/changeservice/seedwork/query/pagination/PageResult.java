package org.dxc.changeservice.seedwork.query.pagination;

import java.util.List;
import java.util.function.Function;

/**
 * Domain-native pagination result. Zero framework dependencies.
 *
 * @param <T> item type carried by this page
 * @param content page content
 * @param pageNumber zero-based page number
 * @param pageSize requested page size
 * @param totalElements total number of matching elements
 * @param sorts sort criteria
 */
public record PageResult<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        List<SortQuery> sorts) {
    /**
     * Validates and normalizes the record components.
     */

    public PageResult {
        content = content == null ? List.of() : List.copyOf(content);
        sorts = sorts == null ? List.of() : List.copyOf(sorts);
    }

    /**
     * Calculates the total number of pages.
     *
     * @return mapped value
     */
    public int totalPages() {
        return pageSize == 0 ? 1 : (int) Math.ceil((double) totalElements / pageSize);
    }

    /**
     * Consumed by PageResponse.from() to populate the hasNext field.
     */
    public boolean hasNext() {
        return pageNumber < totalPages() - 1;
    }

    /**
     * Projects every element using mapper. Pagination metadata is preserved unchanged.
     * Usage: changeRepository.findByStatus(status, req).map(ChangeResponseMapper::toSummary)
     */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(content.stream().map(mapper).toList(), pageNumber, pageSize, totalElements, sorts);
    }
}