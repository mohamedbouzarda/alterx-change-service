// adapter/out/persistence/jpa/predicates/ChangePredicateBuilder.java
package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QChangeJpaEntity;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;

/**
 * Translates a ChangeFilter (pure application record) into a QueryDSL Predicate.
 * This class is the ONLY place in the codebase where ChangeFilter fields are
 * mapped to database column expressions.
 *
 * Null field = "not applied" — the corresponding condition is skipped entirely.
 * An all-null ChangeFilter produces a null Predicate (match everything).
 */
public final class ChangePredicateBuilder {

    private ChangePredicateBuilder() {}

    /**
     * Builds a predicate from the supplied filter.
     *
     * @param filter filter criteria
     * @return predicate built from the filter
     */
    public static Predicate from(ChangeFilter filter) {
        if (filter == null) return null;

        BooleanBuilder booleanBuilder = new BooleanBuilder();
        QChangeJpaEntity qChangeJpaEntity = QChangeJpaEntity.changeJpaEntity;

        if (filter.status() != null)
            booleanBuilder.and(qChangeJpaEntity.status.eq(filter.status()));

        if (filter.riskLevel() != null)
            booleanBuilder.and(qChangeJpaEntity.riskLevel.eq(filter.riskLevel()));

        if (filter.riskScoreMin() != null)
            booleanBuilder.and(qChangeJpaEntity.riskScore.goe(filter.riskScoreMin()));

        if (filter.riskScoreMax() != null)
            booleanBuilder.and(qChangeJpaEntity.riskScore.loe(filter.riskScoreMax()));

        if (filter.probability() != null)
            booleanBuilder.and(qChangeJpaEntity.probability.eq(filter.probability()));

        if (filter.impactLevel() != null)
            booleanBuilder.and(qChangeJpaEntity.impactLevel.eq(filter.impactLevel()));

        if (filter.changeLeadId() != null && !filter.changeLeadId().isBlank())
            booleanBuilder.and(qChangeJpaEntity.changeLeadId.eq(filter.changeLeadId()));

        // containsIgnoreCase generates: LOWER(title) LIKE LOWER('%value%')
        // The GIN trigram index on lower(title) will be used by the PostgreSQL planner.
        if (filter.titleContains() != null && !filter.titleContains().isBlank())
            booleanBuilder.and(qChangeJpaEntity.title.containsIgnoreCase(filter.titleContains().strip()));

        if (filter.descriptionContains() != null && !filter.descriptionContains().isBlank())
            booleanBuilder.and(qChangeJpaEntity.description.containsIgnoreCase(filter.descriptionContains().strip()));

        if (filter.submittedAfter() != null)
            booleanBuilder.and(qChangeJpaEntity.submittedAt.goe(filter.submittedAfter()));

        if (filter.submittedBefore() != null)
            booleanBuilder.and(qChangeJpaEntity.submittedAt.loe(filter.submittedBefore()));

        if (filter.createdAfter() != null)
            booleanBuilder.and(qChangeJpaEntity.createdAt.goe(filter.createdAfter()));

        if (filter.createdBefore() != null)
            booleanBuilder.and(qChangeJpaEntity.createdAt.loe(filter.createdBefore()));

        return booleanBuilder.getValue(); // null if no conditions were added
    }
}