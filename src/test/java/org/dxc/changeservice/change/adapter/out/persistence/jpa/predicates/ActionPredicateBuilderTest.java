package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ActionPredicateBuilder persistence mapper")
class ActionPredicateBuilderTest {

    private static final Instant START = Instant.parse("2026-06-15T08:00:00Z");
    private static final Instant END = Instant.parse("2026-06-16T08:00:00Z");

    @Test
    void given_null_filter_when_predicate_is_built_then_no_predicate_is_returned() {
        assertThat(ActionPredicateBuilder.from(UUID.randomUUID(), null)).isNull();
    }

    @Test
    void given_empty_filter_when_predicate_is_built_then_soft_deleted_changes_are_excluded() {
        Predicate predicate = ActionPredicateBuilder.from(UUID.randomUUID(), ActionFilter.empty());

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("isDeleted = false");
    }

    @Test
    void given_all_action_filters_when_predicate_is_built_then_all_conditions_are_applied() {
        UUID changeId = UUID.fromString("11111111-1111-1111-1111-111111111111");
        ActionFilter filter = ActionFilter.builder()
                .status(ActionStatus.IN_REVIEW)
                .keyContains(" ACT-01 ")
                .titleContains(" network ")
                .descriptionContains(" switch ")
                .hasPendingAssignment(true)
                .createdAfter(START)
                .createdBefore(END)
                .build();

        Predicate predicate = ActionPredicateBuilder.from(changeId, filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains(changeId.toString())
                .contains("IN_REVIEW")
                .contains("ACT-01")
                .contains("network")
                .contains("switch")
                .contains("exists");
    }

    @Test
    void given_no_pending_assignment_filter_when_predicate_is_built_then_negated_pending_condition_is_applied() {
        ActionFilter filter = ActionFilter.builder()
                .hasPendingAssignment(false)
                .build();

        Predicate predicate = ActionPredicateBuilder.from(UUID.randomUUID(), filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("!exists");
    }

    @Test
    void given_blank_string_filters_when_predicate_is_built_then_text_filters_are_ignored() {
        ActionFilter filter = ActionFilter.builder()
                .titleContains("   ")
                .descriptionContains("   ")
                .build();

        Predicate predicate = ActionPredicateBuilder.from(UUID.randomUUID(), filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .doesNotContain("title")
                .doesNotContain("description");
    }
}
