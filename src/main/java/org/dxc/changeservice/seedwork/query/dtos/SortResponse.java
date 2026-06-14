package org.dxc.changeservice.seedwork.query.dtos;

import org.dxc.changeservice.seedwork.query.pagination.SortQuery;

public record SortResponse(String field, String direction) {

    public static SortResponse from(SortQuery sortQuery) {
        return new SortResponse(
                sortQuery.field(),
                sortQuery.direction().name()
        );
    }
}
