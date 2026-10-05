package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.projections.MyAssignedActionProjection;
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

@DisplayName("FilterMyAssignedActionsJpa persistence adapter")
@Import(FilterMyAssignedActionsJpa.class)
class FilterMyAssignedActionsJpaTest extends PostgresJpaAdapterTestSupport {

    private static final String TEAM_LEAD = "team-lead-1";

    @Autowired
    private FilterMyAssignedActionsJpa adapter;

    @Test
    void given_assignments_in_various_states_when_listing_then_only_the_callers_approved_executable_actions_are_returned() {
        UUID change = UUID.randomUUID();
        UUID inProgressAction = UUID.randomUUID();
        UUID readyAction = UUID.randomUUID();
        UUID doneAction = UUID.randomUUID();
        UUID reviewAction = UUID.randomUUID();
        UUID draftAction = UUID.randomUUID();
        UUID otherLeadAction = UUID.randomUUID();
        UUID supersededAction = UUID.randomUUID();
        UUID deletedChange = UUID.randomUUID();
        UUID deletedChangeAction = UUID.randomUUID();

        insertChange(change, "CHG-202605-0001", "Executing", ChangeStatus.IN_PROGRESS,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(inProgressAction, change, "In progress", ActionStatus.IN_PROGRESS, Instant.parse("2026-05-25T09:00:00Z"));
        insertAction(readyAction, change, "Ready", ActionStatus.READY_FOR_EXECUTION, Instant.parse("2026-05-25T09:01:00Z"));
        insertAction(doneAction, change, "Done", ActionStatus.DONE, Instant.parse("2026-05-25T09:02:00Z"));
        insertAction(reviewAction, change, "Still in review", ActionStatus.IN_REVIEW, Instant.parse("2026-05-25T09:03:00Z"));
        insertAction(draftAction, change, "Draft", ActionStatus.DRAFT, Instant.parse("2026-05-25T09:04:00Z"));
        insertAction(otherLeadAction, change, "Someone else", ActionStatus.IN_PROGRESS, Instant.parse("2026-05-25T09:05:00Z"));
        insertAction(supersededAction, change, "Superseded", ActionStatus.IN_PROGRESS, Instant.parse("2026-05-25T09:06:00Z"));
        insertChange(deletedChange, "CHG-202605-0002", "Deleted", ChangeStatus.IN_PROGRESS,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"), Probability.POSSIBLE, ImpactLevel.MAJOR, 12,
                RiskLevel.HIGH, true);
        insertAction(deletedChangeAction, deletedChange, "In deleted change", ActionStatus.IN_PROGRESS,
                Instant.parse("2026-05-25T09:00:00Z"));

        UUID doneAssignment = UUID.randomUUID();
        UUID readyAssignment = UUID.randomUUID();
        UUID inProgressAssignment = UUID.randomUUID();
        Instant decided = Instant.parse("2026-05-25T12:00:00Z");
        insertReviewAssignment(doneAssignment, doneAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:00:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(readyAssignment, readyAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:01:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(inProgressAssignment, inProgressAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:02:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(UUID.randomUUID(), reviewAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:03:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(UUID.randomUUID(), draftAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:04:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(UUID.randomUUID(), otherLeadAction, "team-lead-2",
                Instant.parse("2026-05-25T10:05:00Z"), ReviewDecision.APPROVED, decided);
        UUID superseded = UUID.randomUUID();
        insertReviewAssignment(superseded, supersededAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:06:00Z"), ReviewDecision.APPROVED, decided);
        insertReviewAssignment(UUID.randomUUID(), supersededAction, "team-lead-3",
                Instant.parse("2026-05-25T10:07:00Z"), superseded, ReviewDecision.APPROVED, decided);
        insertReviewAssignment(UUID.randomUUID(), inProgressAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:08:00Z"), ReviewDecision.REJECTED, decided);
        insertReviewAssignment(UUID.randomUUID(), deletedChangeAction, TEAM_LEAD,
                Instant.parse("2026-05-25T10:09:00Z"), ReviewDecision.APPROVED, decided);

        PageResult<MyAssignedActionProjection> result = adapter.findAssigned(TEAM_LEAD, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(3);
        assertThat(result.content()).extracting(MyAssignedActionProjection::getAssignmentId)
                .containsExactly(inProgressAssignment, readyAssignment, doneAssignment);
        assertThat(result.content().get(0)).satisfies(item -> {
            assertThat(item.getChangeId()).isEqualTo(change);
            assertThat(item.getChangeKey()).isEqualTo("CHG-202605-0001");
            assertThat(item.getChangeStatus()).isEqualTo(ChangeStatus.IN_PROGRESS);
            assertThat(item.getRiskLevel()).isEqualTo(RiskLevel.HIGH);
            assertThat(item.getActionId()).isEqualTo(inProgressAction);
            assertThat(item.getActionStatus()).isEqualTo(ActionStatus.IN_PROGRESS);
        });
    }

    @Test
    void given_more_assigned_actions_than_the_page_size_when_listing_then_the_total_counts_every_match() {
        UUID change = UUID.randomUUID();
        insertChange(change, "CHG-202605-0001", "Executing", ChangeStatus.IN_PROGRESS,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        for (int i = 0; i < 3; i++) {
            UUID action = UUID.randomUUID();
            insertAction(action, change, "Action " + i, ActionStatus.IN_PROGRESS,
                    Instant.parse("2026-05-25T09:00:00Z").plusSeconds(i));
            insertReviewAssignment(UUID.randomUUID(), action, TEAM_LEAD,
                    Instant.parse("2026-05-25T10:00:00Z").plusSeconds(i), ReviewDecision.APPROVED,
                    Instant.parse("2026-05-25T12:00:00Z"));
        }

        PageResult<MyAssignedActionProjection> result = adapter.findAssigned(TEAM_LEAD, PageQuery.of(0, 2));

        assertThat(result.content()).hasSize(2);
        assertThat(result.totalElements()).isEqualTo(3);
    }
}
