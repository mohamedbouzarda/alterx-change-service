package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Encapsulates the boilerplate for the Two-Phase Pagination Query.
 * Phase 1: Fetch IDs using a Specification.
 * Phase 2: Fetch Projections by IDs.
 * Phase 3: Re-sorts the unordered Projections back to the original Specification order.
 */
public final class JpaPaginationHelper {

    private JpaPaginationHelper() {}

    /**
     * Runs a two-phase JPA query for stable pagination.
     *
     * @param entityPage entity page value
     * @param entityIdExtractor entity id extractor value
     * @param projectionFetcher projection fetcher value
     * @param projectionIdExtractor projection id extractor value
     * @param pageRequest page request value
     * @return result
     */
    public static <E, P, ID> PageResult<P> executeTwoPhaseQuery(
            Page<E> entityPage,
            Function<E, ID> entityIdExtractor,
            Function<List<ID>, List<P>> projectionFetcher,
            Function<P, ID> projectionIdExtractor,
            PageQuery pageRequest) {

        long totalElements = entityPage.getTotalElements();

        if (entityPage.isEmpty()) {
            return new PageResult<>(List.of(),
                    pageRequest.pageNumber(),
                    pageRequest.pageSize(),
                    0L,
                    pageRequest.sorts());
        }

        // Phase 1: Extract ordered IDs
        List<ID> orderedIds = entityPage.getContent().stream()
                .map(entityIdExtractor)
                .toList();

        // Phase 2: Fetch projections using the provided repository method
        List<P> projections = projectionFetcher.apply(orderedIds);

        // Phase 3: Re-sorts projections to match Phase 1 order
        Map<ID, P> byId = projections.stream()
                .collect(Collectors.toMap(projectionIdExtractor, Function.identity()));

        List<P> ordered = orderedIds.stream()
                .map(byId::get)
                .filter(java.util.Objects::nonNull)
                .toList();

        return new PageResult<>(ordered,
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                totalElements,
                pageRequest.sorts());
    }
}
