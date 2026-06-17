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
     * @return the converted
     */
    public int totalPages() {
        return pageSize == 0 ? 1 : (int) Math.ceil((double) totalElements / pageSize);
    }

    /**
     * Indicates whether another page exists after this one.
     *
     * @return {@code true} when this is not the last page
     */
    public boolean hasNext() {
        return pageNumber < totalPages() - 1;
    }

    /**
     * Projects every element while preserving pagination metadata.
     *
     * @param <R> projected element type
     * @param mapper element projection
     * @return page containing the projected elements
     */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(content.stream().map(mapper).toList(), pageNumber, pageSize, totalElements, sorts);
    }
}
