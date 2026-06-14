package org.dxc.changeservice.seedwork.query.dtos;

import org.dxc.changeservice.seedwork.query.pagination.PageResult;

import java.util.List;

/**
 * Generic paginated response DTO.
 * Wraps PageVO (domain object) into a flat JSON-friendly record.
 * <p>
 * This is WHERE PageVO.hasNext() is finally consumed — it was declared on
 * the domain value object but had no caller until this query layer was created.
 * <p>
 * The frontend uses hasNext to know whether to show a "Load more" button.
 *
 * @param <T> item type carried by this page
 * @param content page content
 * @param pageNumber zero-based page number
 * @param pageSize requested page size
 * @param totalElements total number of matching elements
 * @param totalPages total number of available pages
 * @param hasNext whether another page is available
 * @param sort applied sort metadata
 */
public record PageResponse<T>(
        List<T> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean hasNext,
        List<SortResponse> sort
) {
    /**
     * Factory method — converts the domain PageVO into this response record.
     * Called by every query handler that returns a paginated list.
     */
    public static <T> PageResponse<T> from(PageResult<T> page) {
        return new PageResponse<>(
                page.content(),
                page.pageNumber(),
                page.pageSize(),
                page.totalElements(),
                page.totalPages(),  // domain method: Math.ceil(total / size)
                page.hasNext(),// domain method: pageNumber < totalPages - 1
                page.sorts().stream().map(SortResponse::from).toList()
        );
    }
}
