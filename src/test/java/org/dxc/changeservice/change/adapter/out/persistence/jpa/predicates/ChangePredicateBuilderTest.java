package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangePredicateBuilder persistence mapper")
class ChangePredicateBuilderTest {

    private static final Instant START = Instant.parse("2026-06-15T08:00:00Z");
    private static final Instant END = Instant.parse("2026-06-16T08:00:00Z");

    @Test
    void given_null_or_empty_filter_when_predicate_is_built_then_no_predicate_is_returned() {
        assertThat(ChangePredicateBuilder.from(null)).isNull();
        assertThat(ChangePredicateBuilder.from(ChangeFilter.empty())).isNull();
    }

    @Test
    void given_all_change_filters_when_predicate_is_built_then_all_conditions_are_applied() {
        ChangeFilter filter = ChangeFilter.builder()
                .status(ChangeStatus.IN_PROGRESS)
                .riskLevel(RiskLevel.HIGH)
                .riskScoreMin(6)
                .riskScoreMax(12)
                .probability(Probability.LIKELY)
                .impactLevel(ImpactLevel.MODERATE)
                .changeLeadId("lead-1")
                .titleContains(" database ")
                .descriptionContains(" migration ")
                .createdAfter(START)
                .createdBefore(END)
                .build();

        Predicate predicate = ChangePredicateBuilder.from(filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("IN_PROGRESS")
                .contains("HIGH")
                .contains("lead-1")
                .contains("database")
                .contains("migration");
    }

    @Test
    void given_blank_text_filters_when_predicate_is_built_then_text_conditions_are_skipped() {
        ChangeFilter filter = ChangeFilter.builder()
                .changeLeadId(" ")
                .titleContains(" ")
                .descriptionContains(" ")
                .status(ChangeStatus.DRAFT)
                .build();

        Predicate predicate = ChangePredicateBuilder.from(filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("DRAFT")
                .doesNotContain("changeLeadId")
                .doesNotContain("title")
                .doesNotContain("description");
    }

    @Test
    void given_team_lead_read_scope_when_predicate_is_built_then_current_assignment_visibility_is_applied() {
        ChangeReadScope scope = new ChangeReadScope(
                "team-lead-1", null, false, false, false, true, false);

        Predicate predicate = ChangePredicateBuilder.from(ChangeFilter.empty(), scope);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString()).contains("exists");
    }
}
