package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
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

@DisplayName("GetChangesAssignedToMeJpa persistence adapter")
@Import(GetChangesAssignedToMeJpa.class)
class GetChangesAssignedToMeJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetChangesAssignedToMeJpa adapter;

    @Test
    void given_team_lead_id_when_find_assigned_changes_then_only_pending_assignments_for_team_lead_are_returned() {
        UUID matchingChangeId = UUID.randomUUID();
        UUID decidedChangeId = UUID.randomUUID();
        UUID otherTeamChangeId = UUID.randomUUID();
        UUID matchingActionId = UUID.randomUUID();
        UUID decidedActionId = UUID.randomUUID();
        UUID otherTeamActionId = UUID.randomUUID();
        insertChange(matchingChangeId, "CHG-202605-0001", "Matching change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T10:00:00Z"));
        insertChange(decidedChangeId, "CHG-202605-0002", "Decided change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"));
        insertChange(otherTeamChangeId, "CHG-202605-0003", "Other team change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(matchingActionId, matchingChangeId, "Matching action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T10:05:00Z"));
        insertAction(decidedActionId, decidedChangeId, "Decided action", ActionStatus.READY_FOR_EXECUTION,
                Instant.parse("2026-05-25T09:05:00Z"));
        insertAction(otherTeamActionId, otherTeamChangeId, "Other team action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T08:05:00Z"));
        insertReviewAssignment(UUID.randomUUID(), matchingActionId, "team-lead-1",
                Instant.parse("2026-05-25T10:10:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), decidedActionId, "team-lead-1",
                Instant.parse("2026-05-25T09:10:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-25T09:30:00Z"));
        insertReviewAssignment(UUID.randomUUID(), otherTeamActionId, "team-lead-2",
                Instant.parse("2026-05-25T08:10:00Z"), null, null);

        PageResult<ChangeSummaryProjection> result =
                adapter.findByAssignedTeamLeadId("team-lead-1", PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).singleElement()
                .satisfies(summary -> {
                    assertThat(summary.getId()).isEqualTo(matchingChangeId);
                    assertThat(summary.getActionCount()).isEqualTo(1);
                });
    }
}
