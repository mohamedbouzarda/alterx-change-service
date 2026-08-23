package org.dxc.changeservice.seedwork.query.pagination;

import java.util.Arrays;
import java.util.List;

/**
 * Value object representing pagination and sorting parameters for a query.
 *
 * @param pageNumber zero-based page number
 * @param pageSize requested page size
 * @param sorts sort criteria
 */
public record PageQuery(int pageNumber, int pageSize, List<SortQuery> sorts) {

    private static final int MAX_PAGE_SIZE = 100;

    public PageQuery {
        if (pageNumber < 0)
            throw new IllegalArgumentException("Page number must be >= 0.");
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE)
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE + ".");
        sorts = sorts == null ? List.of() : List.copyOf(sorts);
    }

    /**
     * Creates a PageQuery with the given page number and size, and no sorting.
     *
     * @param pageNumber zero-based page number
     * @param pageSize requested page size
     * @return a new PageQuery instance
     */
    public static PageQuery of(int pageNumber, int pageSize) {
        return new PageQuery(pageNumber, pageSize, List.of());
    }

    /**
     * Creates a PageQuery with the given page number, size, and sort criteria.
     *
     * @param pageNumber zero-based page number
     * @param pageSize requested page size
     * @param sorts sort criteria
     * @return a new PageQuery instance
     */
    public static PageQuery of(int pageNumber, int pageSize, SortQuery... sorts) {
        return new PageQuery(pageNumber, pageSize, sorts == null ? List.of() : Arrays.asList(sorts));
    }
}
