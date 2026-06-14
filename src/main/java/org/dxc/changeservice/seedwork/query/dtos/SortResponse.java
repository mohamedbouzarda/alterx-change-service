package org.dxc.changeservice.seedwork.query.dtos;

import org.dxc.changeservice.seedwork.query.pagination.SortQuery;

/**
 * HTTP response payload for sort.
 *
 * @param field field name
 * @param direction sort direction
 */
public record SortResponse(String field, String direction) {

    /**
     * Builds a predicate from the supplied filter.
     *
     * @param sortQuery sort query value
     * @return predicate built from the filter
     */
    public static SortResponse from(SortQuery sortQuery) {
        return new SortResponse(
                sortQuery.field(),
                sortQuery.direction().name()
        );
    }
}
