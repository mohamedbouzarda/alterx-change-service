package org.dxc.changeservice.seedwork.query.pagination;

public record SortQuery(String field, SortDirection direction) {

    public SortQuery {
        if (field == null || field.isBlank())
            throw new IllegalArgumentException("Sort field must not be blank.");

        field = field.strip();

        if (direction == null)
            direction = SortDirection.ASC;

    }

    public static SortQuery asc(String field) {
        return new SortQuery(field, SortDirection.ASC);
    }

    public static SortQuery desc(String field) {
        return new SortQuery(field, SortDirection.DESC);
    }
}
