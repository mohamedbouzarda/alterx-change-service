package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.SortDirection;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

/**
 * Maps jpa sort mapper data between layers.
 */
public final class JpaSortMapper {

    private JpaSortMapper() {
    }

    /**
     * Maps the service sort query to a Spring Data sort.
     *
     * @param request request payload
     * @param allowedSortFields allowed sort fields
     * @param defaultSort default sort
     * @return mapped target representation
     */
    public static Sort toSpringSort(
            PageQuery request,
            Map<String, String> allowedSortFields,
            SortQuery defaultSort
    ) {
        List<SortQuery> requestedSorts =
                request.sorts().isEmpty() ? List.of(defaultSort) : request.sorts();

        return Sort.by(
                requestedSorts.stream()
                        .map(sortQuery -> toSpringOrder(sortQuery, allowedSortFields))
                        .toList()
        );
    }

    private static Sort.Order toSpringOrder(
            SortQuery sortQuery,
            Map<String, String> allowedFields
    ) {
        String jpaProperty = allowedFields.get(sortQuery.field());

        if (jpaProperty == null) {
            throw new IllegalArgumentException(
                    "Unsupported sorts field: " + sortQuery.field()
            );
        }

        Sort.Direction direction =
                sortQuery.direction() == SortDirection.DESC
                        ? Sort.Direction.DESC
                        : Sort.Direction.ASC;

        return new Sort.Order(direction, jpaProperty);
    }
}