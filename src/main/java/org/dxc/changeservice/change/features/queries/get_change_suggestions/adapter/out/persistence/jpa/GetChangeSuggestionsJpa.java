package org.dxc.changeservice.change.features.queries.get_change_suggestions.adapter.out.persistence.jpa;

import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.Tuple;
import com.querydsl.core.types.dsl.CaseBuilder;
import com.querydsl.core.types.dsl.NumberExpression;
import com.querydsl.jpa.impl.JPAQuery;
import jakarta.persistence.EntityManager;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.QChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates.ChangePredicateBuilder;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.out.IGetChangeSuggestions;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.projections.ChangeSuggestionProjection;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Persistence adapter executing ranked Change autocomplete queries.
 */
@Repository
public class GetChangeSuggestionsJpa implements IGetChangeSuggestions {

    private static final QChangeJpaEntity CHANGE = QChangeJpaEntity.changeJpaEntity;

    private final EntityManager entityManager;

    public GetChangeSuggestionsJpa(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChangeSuggestionProjection> findSuggestions(String text, int limit, ChangeReadScope readScope) {
        String queryText = text.trim();

        NumberExpression<Integer> rank = new CaseBuilder()
                .when(CHANGE.changeKey.equalsIgnoreCase(queryText)).then(1)
                .when(CHANGE.changeKey.startsWithIgnoreCase(queryText)).then(2)
                .when(CHANGE.changeKey.containsIgnoreCase(queryText)).then(3)
                .when(CHANGE.title.startsWithIgnoreCase(queryText)).then(4)
                .when(CHANGE.title.containsIgnoreCase(queryText)).then(5)
                .otherwise(6);

        BooleanBuilder whereClause = new BooleanBuilder();
        whereClause.and(CHANGE.changeKey.containsIgnoreCase(queryText)
                .or(CHANGE.title.containsIgnoreCase(queryText)));
        ChangePredicateBuilder.addReadScopePredicate(whereClause, readScope);

        List<Tuple> rows = new JPAQuery<Void>(entityManager)
                .select(CHANGE.id, CHANGE.changeKey, CHANGE.title)
                .from(CHANGE)
                .where(whereClause)
                .orderBy(rank.asc(), CHANGE.createdAt.desc())
                .limit(limit)
                .fetch();

        return rows.stream()
                .map(tuple -> new ChangeSuggestionProjection(
                        tuple.get(CHANGE.id),
                        tuple.get(CHANGE.changeKey),
                        tuple.get(CHANGE.title)))
                .toList();
    }
}
