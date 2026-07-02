package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QChangeJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;

/**
  * Builds Querydsl predicates for Change filters.
 *
 * @author SAADEN Yassin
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
        if (filter == null) {
            return null;
        }

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        addStatusAndRiskPredicates(booleanBuilder, filter);
        addOwnershipAndTextPredicates(booleanBuilder, filter);
        addCreatedAtPredicates(booleanBuilder, filter);

        return booleanBuilder.getValue();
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
        if (filter.changeClientCampusId() != null && !filter.changeClientCampusId().isBlank()) {
            builder.and(CHANGE.changeClientCampusId.eq(filter.changeClientCampusId().strip()));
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
