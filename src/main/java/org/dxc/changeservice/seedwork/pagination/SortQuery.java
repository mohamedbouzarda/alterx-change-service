package org.dxc.changeservice.seedwork.query.pagination;

/**
 * Value object representing sort criteria for a query.
 *
 * @param field field name to sort on
 * @param direction sort direction (ASC or DESC)
 */
public record SortQuery(String field, SortDirection direction) {

    public SortQuery {
        if (field == null || field.isBlank())
            throw new IllegalArgumentException("Sort field must not be blank.");

        field = field.strip();

        if (direction == null)
            direction = SortDirection.ASC;
    }

    /**
     * Creates an ascending sort query for the given field.
     *
     * @param field the field name
     * @return a new SortQuery with ASC direction
     */
    public static SortQuery asc(String field) {
        return new SortQuery(field, SortDirection.ASC);
    }

    /**
     * Creates a descending sort query for the given field.
     *
     * @param field the field name
     * @return a new SortQuery with DESC direction
     */
    public static SortQuery desc(String field) {
        return new SortQuery(field, SortDirection.DESC);
    }
}
