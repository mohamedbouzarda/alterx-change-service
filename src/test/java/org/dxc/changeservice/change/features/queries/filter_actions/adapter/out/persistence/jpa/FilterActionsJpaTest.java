package org.dxc.changeservice.change.features.queries.filter_actions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.common.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FilterActionsJpa persistence adapter")
@Import(FilterActionsJpa.class)
class FilterActionsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private FilterActionsJpa adapter;

    @Test
    void given_action_filter_when_filtering_actions_then_predicate_and_summary_counts_are_applied() {
        UUID changeId = UUID.randomUUID();
        UUID matchingActionId = UUID.randomUUID();
        UUID decidedActionId = UUID.randomUUID();
        UUID otherChangeId = UUID.randomUUID();
        UUID otherChangeActionId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0001", "Parent change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertChange(otherChangeId, "CHG-202605-0002", "Other change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:30:00Z"));
        insertAction(matchingActionId, changeId, "Prepare gateway rollout", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        insertAction(decidedActionId, changeId, "Prepare decided rollout", ActionStatus.READY_FOR_EXECUTION,
                Instant.parse("2026-05-25T10:00:00Z"));
        insertAction(otherChangeActionId, otherChangeId, "Prepare other rollout", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T11:00:00Z"));
        insertReviewAssignment(UUID.randomUUID(), matchingActionId, "team-lead-1",
                Instant.parse("2026-05-25T09:10:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), matchingActionId, "team-lead-2",
                Instant.parse("2026-05-25T09:20:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-25T09:40:00Z"));
        insertReviewAssignment(UUID.randomUUID(), decidedActionId, "team-lead-1",
                Instant.parse("2026-05-25T10:10:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-25T10:40:00Z"));

        ActionFilter filter = ActionFilter.builder()
                .changeId(changeId)
                .status(ActionStatus.IN_REVIEW)
                .titleContains("gateway")
                .hasPendingAssignment(true)
                .build();

        PageResult<ActionSummaryProjection> result = adapter.filter(filter, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).singleElement()
                .satisfies(summary -> {
                    assertThat(summary.getId()).isEqualTo(matchingActionId);
                    assertThat(summary.getChangeId()).isEqualTo(changeId);
                    assertThat(summary.getAssignmentCount()).isEqualTo(2);
                    assertThat(summary.getPendingAssignmentCount()).isEqualTo(1);
                });
    }
}
