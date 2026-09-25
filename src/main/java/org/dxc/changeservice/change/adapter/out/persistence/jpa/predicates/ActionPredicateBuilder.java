package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPAExpressions;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;

import java.util.UUID;

/**
 * Builds QueryDSL predicates for action queries.
 */
public final class ActionPredicateBuilder {

    private ActionPredicateBuilder() {
    }

    /**
     * Builds a QueryDSL predicate for filtering actions within a change.
     *
     * @param changeId change aggregate identifier
     * @param filter filter criteria
     * @return predicate built from the filter
     */
    public static Predicate from(UUID changeId, ActionFilter filter) {
        if (filter == null) return null;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QActionJpaEntity qActionJpaEntity = QActionJpaEntity.actionJpaEntity;

        booleanBuilder.and(qActionJpaEntity.change.id.eq(changeId));

        if (filter.status() != null)
            booleanBuilder.and(qActionJpaEntity.status.eq(filter.status()));

        if (filter.keyContains() != null && !filter.keyContains().isBlank())
            booleanBuilder.and(qActionJpaEntity.actionKey.containsIgnoreCase(filter.keyContains().strip()));

        if (filter.titleContains() != null && !filter.titleContains().isBlank())
            booleanBuilder.and(qActionJpaEntity.title.containsIgnoreCase(filter.titleContains().strip()));

        if (filter.descriptionContains() != null && !filter.descriptionContains().isBlank())
            booleanBuilder.and(qActionJpaEntity.description.containsIgnoreCase(filter.descriptionContains().strip()));

        // hasPendingAssignment: true  → at least one assignment with null decision
        //                       false → no pending assignments (all decided or none assigned)
        if (filter.hasPendingAssignment() != null) {
            QReviewAssignmentJpaEntity qReviewAssignment =
                    QReviewAssignmentJpaEntity.reviewAssignmentJpaEntity;
            QReviewAssignmentJpaEntity qSuccessor =
                    new QReviewAssignmentJpaEntity("actionAssignmentSuccessor");

            var assignmentHasSuccessor = JPAExpressions
                    .selectOne()
                    .from(qSuccessor)
                    .where(qSuccessor.previousAssignmentId.eq(qReviewAssignment.id))
                    .exists();

            var pendingAssignmentExists = JPAExpressions
                    .selectOne()
                    .from(qReviewAssignment)
                    .where(
                            qReviewAssignment.action.eq(qActionJpaEntity),
                            qReviewAssignment.reviewDecision.isNull(),
                            assignmentHasSuccessor.not()
                    )
                    .exists();

            if (filter.hasPendingAssignment()) {
                booleanBuilder.and(pendingAssignmentExists);
            } else {
                booleanBuilder.and(pendingAssignmentExists.not());
            }
        }

        if (filter.createdAfter() != null)
            booleanBuilder.and(qActionJpaEntity.createdAt.goe(filter.createdAfter()));

        if (filter.createdBefore() != null)
            booleanBuilder.and(qActionJpaEntity.createdAt.loe(filter.createdBefore()));

        booleanBuilder.and(qActionJpaEntity.change.isDeleted.eq(false));
        return booleanBuilder.getValue();
    }
}
