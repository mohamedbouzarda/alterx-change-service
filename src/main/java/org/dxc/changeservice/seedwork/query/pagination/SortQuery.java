package org.dxc.changeservice.seedwork.query.pagination;

/**
 * Query data for sort.
 *
 * @param field field name
 * @param direction sort direction
 */
public record SortQuery(String field, SortDirection direction) {
    /**
     * Validates and normalizes the record components.
     */

    public SortQuery {
        if (field == null || field.isBlank())
            throw new IllegalArgumentException("Sort field must not be blank.");

        field = field.strip();

        if (direction == null)
            direction = SortDirection.ASC;

    }

    /**
     * Creates an ascending sort query.
     *
     * @param field field value
     * @return result
     */
    public static SortQuery asc(String field) {
        return new SortQuery(field, SortDirection.ASC);
    }

    /**
     * Creates a descending sort query.
     *
     * @param field field value
     * @return result
     */
    public static SortQuery desc(String field) {
        return new SortQuery(field, SortDirection.DESC);
    }
}
