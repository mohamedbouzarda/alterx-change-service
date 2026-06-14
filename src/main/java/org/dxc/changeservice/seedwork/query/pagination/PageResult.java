package org.dxc.changeservice.seedwork.query.pagination;

import java.util.List;
import java.util.function.Function;

/**
 * Domain-native pagination result. Zero framework dependencies.
 */
public record PageResult<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        List<SortQuery> sorts) {

    public PageResult {
        content = content == null ? List.of() : List.copyOf(content);
        sorts = sorts == null ? List.of() : List.copyOf(sorts);
    }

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