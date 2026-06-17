package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.out.persistence.jpa;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates.ReviewAssignmentPredicateBuilder;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IReviewAssignmentJpaRepository;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.out.IFilterReviewAssignments;
import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.JpaPaginationHelper;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.JpaSortMapper;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
/**
 * Outbound adapter supporting the filter review assignments jpa feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class FilterReviewAssignmentsJpa implements IFilterReviewAssignments {
    private static final Map<String, String> REVIEW_ASSIGNMENT_SORT_FIELDS = Map.of(
            "assignedAt", "assignedAt",
            "reviewedAt", "reviewedAt",
            "teamLeadId", "teamLeadId",
            "reviewDecision", "reviewDecision"
    );

    private static final SortQuery DEFAULT_REVIEW_ASSIGNMENT_SORT = SortQuery.desc("assignedAt");

    private final IReviewAssignmentJpaRepository jpaRepository;
    /**
     * Initializes FilterReviewAssignmentsJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public FilterReviewAssignmentsJpa(IReviewAssignmentJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Applies the supplied filter to the read model.
     *
     * @param filter filter criteria
     * @param req req
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public PageResult<ReviewAssignmentSummaryProjection> filter(ReviewAssignmentFilter filter,
                                                                PageQuery req) {
        Predicate predicate = ReviewAssignmentPredicateBuilder.from(filter);
        Pageable pageable = PageRequest.of(
                req.pageNumber(), req.pageSize(),
                JpaSortMapper.toSpringSort(req, REVIEW_ASSIGNMENT_SORT_FIELDS, DEFAULT_REVIEW_ASSIGNMENT_SORT));

        Page<ReviewAssignmentJpaEntity> entityPage = (predicate != null)
                ? jpaRepository.findAll(predicate, pageable)
                : jpaRepository.findAll(pageable);

        return JpaPaginationHelper.executeTwoPhaseQuery(
                entityPage,
                ReviewAssignmentJpaEntity::getId,
                jpaRepository::findSummariesByIds,
                ReviewAssignmentSummaryProjection::getId,
                req);
    }
}
