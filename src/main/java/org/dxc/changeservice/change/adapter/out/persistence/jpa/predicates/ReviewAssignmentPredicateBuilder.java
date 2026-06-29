package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPAExpressions;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;

/**
 * Builds QueryDSL predicates for review assignment queries.
 */
public final class ReviewAssignmentPredicateBuilder {

    private ReviewAssignmentPredicateBuilder() {
    }

    /**
     * Builds a predicate from the supplied filter.
     *
     * @param filter filter criteria
     * @return predicate built from the filter
     */
    public static Predicate from(ReviewAssignmentFilter filter) {
        if (filter == null) return null;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QReviewAssignmentJpaEntity qReviewAssignmentJpaEntity = QReviewAssignmentJpaEntity.reviewAssignmentJpaEntity;
        QReviewAssignmentJpaEntity qSuccessor =
                new QReviewAssignmentJpaEntity("reviewAssignmentSuccessor");
        var assignmentHasSuccessor = JPAExpressions
                .selectOne()
                .from(qSuccessor)
                .where(qSuccessor.previousAssignmentId.eq(qReviewAssignmentJpaEntity.id))
                .exists();

        if (filter.actionId() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.action.id.eq(filter.actionId()));

        // Traverse the JPA join path: qReviewAssignmentJpaEntity → action → change
        if (filter.changeId() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.action.change.id.eq(filter.changeId()));

        if (filter.teamLeadId() != null && !filter.teamLeadId().isBlank())
            booleanBuilder.and(qReviewAssignmentJpaEntity.teamLeadId.eq(filter.teamLeadId()));

        // isPending takes priority. If true, decision filter is irrelevant.
        if (filter.isPending() != null) {
            if (filter.isPending())
                booleanBuilder.and(qReviewAssignmentJpaEntity.reviewDecision.isNull()
                        .and(assignmentHasSuccessor.not()));
            else
                booleanBuilder.and(qReviewAssignmentJpaEntity.reviewDecision.isNotNull()
                        .or(assignmentHasSuccessor));
        } else if (filter.decision() != null) {
            // Only apply decision filter if isPending is not set
            booleanBuilder.and(qReviewAssignmentJpaEntity.reviewDecision.eq(filter.decision()));
        }

        if (filter.assignedAfter() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.assignedAt.goe(filter.assignedAfter()));

        if (filter.assignedBefore() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.assignedAt.loe(filter.assignedBefore()));

        if (filter.reviewedAfter() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.reviewedAt.goe(filter.reviewedAfter()));

        if (filter.reviewedBefore() != null)
            booleanBuilder.and(qReviewAssignmentJpaEntity.reviewedAt.loe(filter.reviewedBefore()));

        booleanBuilder.and(qReviewAssignmentJpaEntity.action.change.isDeleted.eq(false));
        return booleanBuilder.getValue();
    }
}
