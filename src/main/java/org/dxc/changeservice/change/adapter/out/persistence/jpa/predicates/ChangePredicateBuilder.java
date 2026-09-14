package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.JPAExpressions;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;

/**
  * Builds Querydsl predicates for Change filters.
 *
 */
public final class ChangePredicateBuilder {

    private static final QChangeJpaEntity CHANGE = QChangeJpaEntity.changeJpaEntity;

    private ChangePredicateBuilder() {
    }

    /**
     * Converts application filter criteria into a QueryDSL predicate.
     *
     * @param filter criteria to apply
     * @return predicate containing every supplied criterion
     */
    public static Predicate from(ChangeFilter filter) {
        return from(filter, ChangeReadScope.fullAccess());
    }

    /** Applies request criteria and the server-derived visibility scope. */
    public static Predicate from(ChangeFilter filter, ChangeReadScope readScope) {
        if (filter == null) {
            return null;
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        addStatusAndRiskPredicates(booleanBuilder, filter);
        addOwnershipAndTextPredicates(booleanBuilder, filter);
        addCreatedAtPredicates(booleanBuilder, filter);
        addReadScopePredicate(booleanBuilder, readScope);

        return booleanBuilder.getValue();
    }

    private static void addReadScopePredicate(BooleanBuilder builder, ChangeReadScope scope) {
        if (scope == null || scope.unrestricted()) {
            return;
        }

        BooleanBuilder visibility = new BooleanBuilder();
        if (scope.allowOwnChanges()) {
            visibility.or(CHANGE.changeLeadId.eq(scope.callerId()));
        }
        if (scope.allowClientCampusChanges()) {
            visibility.or(CHANGE.clientCampusId.eq(scope.callerCampusId()));
        }
        if (scope.allowOwnerCampusChanges()) {
            visibility.or(CHANGE.ownerCampusId.eq(scope.callerCampusId()));
        }
        if (scope.allowAssignedTeamLeadChanges()) {
            visibility.or(hasCurrentTeamLeadAssignment(scope.callerId()));
        }
        builder.and(visibility);
    }

    private static BooleanExpression hasCurrentTeamLeadAssignment(String teamLeadId) {
        QReviewAssignmentJpaEntity assignment =
                new QReviewAssignmentJpaEntity("changeAccessAssignment");
        QReviewAssignmentJpaEntity successor =
                new QReviewAssignmentJpaEntity("changeAccessAssignmentSuccessor");

        return JPAExpressions.selectOne()
                .from(assignment)
                .where(
                        assignment.action.change.eq(CHANGE),
                        assignment.teamLeadId.eq(teamLeadId),
                        JPAExpressions.selectOne()
                                .from(successor)
                                .where(successor.previousAssignmentId.eq(assignment.id))
                                .notExists()
                )
                .exists();
    }

    private static void addStatusAndRiskPredicates(BooleanBuilder builder, ChangeFilter filter) {
        if (filter.status() != null) {
            builder.and(CHANGE.status.eq(filter.status()));
        }
        if (filter.riskLevel() != null) {
            builder.and(CHANGE.riskLevel.eq(filter.riskLevel()));
        }
        if (filter.riskScoreMin() != null) {
            builder.and(CHANGE.riskScore.goe(filter.riskScoreMin()));
        }
        if (filter.riskScoreMax() != null) {
            builder.and(CHANGE.riskScore.loe(filter.riskScoreMax()));
        }
        if (filter.probability() != null) {
            builder.and(CHANGE.probability.eq(filter.probability()));
        }
        if (filter.impactLevel() != null) {
            builder.and(CHANGE.impactLevel.eq(filter.impactLevel()));
        }
    }

    private static void addOwnershipAndTextPredicates(BooleanBuilder builder, ChangeFilter filter) {
        if (filter.changeLeadId() != null && !filter.changeLeadId().isBlank()) {
            builder.and(CHANGE.changeLeadId.eq(filter.changeLeadId()));
        }
        if (filter.clientCampusId() != null && !filter.clientCampusId().isBlank()) {
            builder.and(CHANGE.clientCampusId.eq(filter.clientCampusId().strip()));
        }
        if (filter.ownerCampusId() != null && !filter.ownerCampusId().isBlank()) {
            builder.and(CHANGE.ownerCampusId.eq(filter.ownerCampusId().strip()));
        }
        if (filter.keyContains() != null && !filter.keyContains().isBlank()) {
            builder.and(CHANGE.changeKey.containsIgnoreCase(filter.keyContains().strip()));
        }
        if (filter.titleContains() != null && !filter.titleContains().isBlank()) {
            builder.and(CHANGE.title.containsIgnoreCase(filter.titleContains().strip()));
        }
        if (filter.descriptionContains() != null && !filter.descriptionContains().isBlank()) {
            builder.and(CHANGE.description.containsIgnoreCase(filter.descriptionContains().strip()));
        }
    }

    private static void addCreatedAtPredicates(BooleanBuilder builder, ChangeFilter filter) {
        if (filter.createdAfter() != null) {
            builder.and(CHANGE.createdAt.goe(filter.createdAfter()));
        }
        if (filter.createdBefore() != null) {
            builder.and(CHANGE.createdAt.loe(filter.createdBefore()));
        }
    }
}
