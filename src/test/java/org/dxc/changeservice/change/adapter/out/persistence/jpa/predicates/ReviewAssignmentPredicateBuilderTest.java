package org.dxc.changeservice.change.adapter.out.persistence.jpa.predicates;

import com.querydsl.core.types.Predicate;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ReviewAssignmentPredicateBuilder persistence mapper")
class ReviewAssignmentPredicateBuilderTest {

    private static final Instant START = Instant.parse("2026-06-15T08:00:00Z");
    private static final Instant END = Instant.parse("2026-06-16T08:00:00Z");

    @Test
    void given_null_filter_when_predicate_is_built_then_no_predicate_is_returned() {
        assertThat(ReviewAssignmentPredicateBuilder.from(UUID.randomUUID(), UUID.randomUUID(), null)).isNull();
    }

    @Test
    void given_empty_filter_when_predicate_is_built_then_soft_deleted_changes_are_excluded() {
        Predicate predicate = ReviewAssignmentPredicateBuilder.from(
                UUID.randomUUID(), UUID.randomUUID(), ReviewAssignmentFilter.empty());

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("isDeleted = false");
    }

    @Test
    void given_all_assignment_filters_when_predicate_is_built_then_all_conditions_are_applied() {
        UUID actionId = UUID.fromString("22222222-2222-2222-2222-222222222222");
        UUID changeId = UUID.fromString("33333333-3333-3333-3333-333333333333");
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .teamLeadId("team-lead-1")
                .decision(ReviewDecision.APPROVED)
                .assignedAfter(START)
                .assignedBefore(END)
                .reviewedAfter(START)
                .reviewedBefore(END)
                .build();

        Predicate predicate = ReviewAssignmentPredicateBuilder.from(changeId, actionId, filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains(actionId.toString())
                .contains(changeId.toString())
                .contains("team-lead-1")
                .contains("APPROVED");
    }

    @Test
    void given_pending_filter_when_predicate_is_built_then_decision_filter_is_ignored() {
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .isPending(true)
                .decision(ReviewDecision.REJECTED)
                .build();

        Predicate predicate = ReviewAssignmentPredicateBuilder.from(
                UUID.randomUUID(), UUID.randomUUID(), filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("reviewDecision is null")
                .doesNotContain("REJECTED");
    }

    @Test
    void given_not_pending_filter_when_predicate_is_built_then_review_decision_must_exist() {
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .isPending(false)
                .build();

        Predicate predicate = ReviewAssignmentPredicateBuilder.from(
                UUID.randomUUID(), UUID.randomUUID(), filter);

        assertThat(predicate).isNotNull();
        assertThat(predicate.toString())
                .contains("reviewDecision is not null");
    }
}
