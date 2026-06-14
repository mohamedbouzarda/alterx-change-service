package org.dxc.changeservice.seedwork.query.pagination;

import java.util.Arrays;
import java.util.List;

/**
 * Query data for page.
 *
 * @param pageNumber zero-based page number
 * @param pageSize requested page size
 * @param sorts sort criteria
 */
public record PageQuery(int pageNumber, int pageSize, List<SortQuery> sorts) {

    private static final int MAX_PAGE_SIZE = 100;
    /**
     * Validates and normalizes the record components.
     */

    public PageQuery {
        if (pageNumber < 0)
            throw new IllegalArgumentException("Page number must be >= 0.");
        if (pageSize < 1 || pageSize > MAX_PAGE_SIZE)
            throw new IllegalArgumentException(
                    "Page size must be between 1 and " + MAX_PAGE_SIZE + ".");
        sorts = sorts == null ? List.of() : List.copyOf(sorts);
    }

    /**
     * Creates a value object from the supplied input.
     *
     * @param pageNumber page number value
     * @param pageSize page size value
     * @return result
     */
    public static PageQuery of(int pageNumber, int pageSize) {
        return new PageQuery(pageNumber, pageSize, List.of());
    }
    /**
     * Creates a value object from the supplied input.
     *
     * @param pageNumber page number value
     * @param pageSize page size value
     * @param sorts sorts value
     * @return result
     */
    public static PageQuery of(int pageNumber, int pageSize, SortQuery... sorts) {
        return new PageQuery(pageNumber, pageSize, sorts == null ? List.of() : Arrays.asList(sorts));
    }
}
