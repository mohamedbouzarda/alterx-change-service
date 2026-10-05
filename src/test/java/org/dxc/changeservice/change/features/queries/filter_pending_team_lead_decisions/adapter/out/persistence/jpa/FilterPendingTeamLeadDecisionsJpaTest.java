package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.projections.PendingTeamLeadDecisionProjection;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FilterPendingTeamLeadDecisionsJpa persistence adapter")
@Import(FilterPendingTeamLeadDecisionsJpa.class)
class FilterPendingTeamLeadDecisionsJpaTest extends PostgresJpaAdapterTestSupport {

    private static final String TEAM_LEAD = "team-lead-1";

    @Autowired
    private FilterPendingTeamLeadDecisionsJpa adapter;

    @Test
    void given_assignments_in_various_states_when_listing_then_only_the_callers_undecided_current_reviews_are_returned() {
        UUID reviewChange = UUID.randomUUID();
        UUID reviewAction = UUID.randomUUID();
        UUID otherReviewAction = UUID.randomUUID();
        UUID draftChange = UUID.randomUUID();
        UUID draftAction = UUID.randomUUID();
        UUID executionChange = UUID.randomUUID();
        UUID executionAction = UUID.randomUUID();

        insertChange(reviewChange, "CHG-202605-0001", "In review", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(reviewAction, reviewChange, "Pending action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        insertAction(otherReviewAction, reviewChange, "Other pending action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:05:00Z"));
        insertChange(draftChange, "CHG-202605-0002", "Draft", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(draftAction, draftChange, "Draft action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        insertChange(executionChange, "CHG-202605-0003", "Executing", ChangeStatus.IN_PROGRESS,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(executionAction, executionChange, "Executing action", ActionStatus.IN_PROGRESS,
                Instant.parse("2026-05-25T09:00:00Z"));

        UUID older = UUID.randomUUID();
        UUID newer = UUID.randomUUID();
        UUID decided = UUID.randomUUID();
        UUID someoneElse = UUID.randomUUID();
        UUID superseded = UUID.randomUUID();
        UUID replacement = UUID.randomUUID();
        UUID inDraftChange = UUID.randomUUID();
        UUID inExecution = UUID.randomUUID();

        insertReviewAssignment(newer, otherReviewAction, TEAM_LEAD,
                Instant.parse("2026-05-25T11:00:00Z"), null, null);
        insertReviewAssignment(older, reviewAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:00:00Z"), null, null);
        insertReviewAssignment(decided, reviewAction, TEAM_LEAD,
                Instant.parse("2026-05-25T09:00:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-25T09:30:00Z"));
        insertReviewAssignment(someoneElse, reviewAction, "team-lead-2",
                Instant.parse("2026-05-25T08:00:00Z"), null, null);
        insertReviewAssignment(superseded, otherReviewAction, TEAM_LEAD,
                Instant.parse("2026-05-25T07:00:00Z"), null, null);
        insertReviewAssignment(replacement, otherReviewAction, "team-lead-3",
                Instant.parse("2026-05-25T07:30:00Z"), superseded, null, null);
        insertReviewAssignment(inDraftChange, draftAction, TEAM_LEAD,
                Instant.parse("2026-05-25T06:00:00Z"), null, null);
        insertReviewAssignment(inExecution, executionAction, TEAM_LEAD,
                Instant.parse("2026-05-25T05:00:00Z"), null, null);

        PageResult<PendingTeamLeadDecisionProjection> result = adapter.findPending(TEAM_LEAD, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(PendingTeamLeadDecisionProjection::getAssignmentId)
                .containsExactly(older, newer);
        assertThat(result.content().get(0)).satisfies(item -> {
            assertThat(item.getChangeId()).isEqualTo(reviewChange);
            assertThat(item.getChangeKey()).isEqualTo("CHG-202605-0001");
            assertThat(item.getChangeTitle()).isEqualTo("In review");
            assertThat(item.getActionId()).isEqualTo(reviewAction);
            assertThat(item.getActionTitle()).isEqualTo("Pending action");
        });
    }

    @Test
    void given_more_pending_reviews_than_the_page_size_when_listing_then_the_total_counts_every_match() {
        UUID change = UUID.randomUUID();
        UUID action = UUID.randomUUID();
        insertChange(change, "CHG-202605-0001", "In review", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(action, change, "Pending action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        for (int i = 0; i < 3; i++) {
            insertReviewAssignment(UUID.randomUUID(), action, TEAM_LEAD,
                    Instant.parse("2026-05-25T10:00:00Z").plusSeconds(i), null, null);
        }

        PageResult<PendingTeamLeadDecisionProjection> result = adapter.findPending(TEAM_LEAD, PageQuery.of(0, 2));

        assertThat(result.content()).hasSize(2);
        assertThat(result.totalElements()).isEqualTo(3);
    }
}
