package org.dxc.changeservice.seedwork.adapter.in.web.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.SortDirection;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;

import java.util.List;

/**
 * Maps web pagination mapper data between layers.
 */
public final class WebPaginationMapper {

    private WebPaginationMapper() {
    }

    /**
     * Maps HTTP pagination and sort parameters to an application query object.
     *
     * <p>Supported sort forms:</p>
     * <pre>{@code
     * ?sorts=createdAt,desc
     * ?sorts=createdAt,desc&sorts=title,asc
     * }</pre>
     *
     * @param page requested zero-based page number
     * @param size requested page size
     * @param sortParams raw query string sort parameters
     * @return normalized page query
     */
    public static PageQuery toPageQuery(int page, int size, List<String> sortParams) {
        if (sortParams == null || sortParams.isEmpty()) {
            return PageQuery.of(page, size);
        }

        List<String> normalizedSorts = normalizeSortParams(sortParams);

        List<SortQuery> orders = normalizedSorts.stream()
                .filter(s -> s != null && !s.isBlank())
                .map(WebPaginationMapper::parseSort)
                .toList();

        return new PageQuery(page, size, orders);
    }

    private static List<String> normalizeSortParams(List<String> sortParams) {
        if (sortParams.size() % 2 != 0) {
            return sortParams;
        }

        java.util.ArrayList<String> normalized = new java.util.ArrayList<>();
        for (int i = 0; i < sortParams.size(); i += 2) {
            String field = sortParams.get(i);
            String direction = sortParams.get(i + 1);
            if (!isDirection(direction)) {
                return sortParams;
            }
            normalized.add(field + "," + direction);
        }
        return normalized;
    }

    private static boolean isDirection(String raw) {
        return raw != null && (raw.equalsIgnoreCase("asc") || raw.equalsIgnoreCase("desc"));
    }

    private static SortQuery parseSort(String raw) {
        String[] parts = raw.split(",");

        String field = parts[0].strip();

        SortDirection direction = SortDirection.ASC;
        if (parts.length > 1 && parts[1].equalsIgnoreCase("desc")) {
            direction = SortDirection.DESC;
        }

        return new SortQuery(field, direction);
    }
}
