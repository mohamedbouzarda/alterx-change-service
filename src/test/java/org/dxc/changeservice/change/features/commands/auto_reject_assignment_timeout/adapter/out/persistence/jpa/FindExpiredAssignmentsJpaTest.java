package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.ExpiredAssignment;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FindExpiredAssignmentsJpa persistence adapter")
@Import(FindExpiredAssignmentsJpa.class)
class FindExpiredAssignmentsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private FindExpiredAssignmentsJpa adapter;

    @Test
    void given_cutoff_when_expired_assignments_are_found_then_only_pending_in_review_team_review_rows_are_returned() {
        Instant cutoff = Instant.parse("2026-05-25T08:00:00Z");
        UUID matchingChangeId = UUID.randomUUID();
        UUID matchingActionId = UUID.randomUUID();
        UUID freshChangeId = UUID.randomUUID();
        UUID freshActionId = UUID.randomUUID();
        UUID decidedChangeId = UUID.randomUUID();
        UUID decidedActionId = UUID.randomUUID();
        UUID wrongStatusChangeId = UUID.randomUUID();
        UUID wrongStatusActionId = UUID.randomUUID();
        UUID reworkedChangeId = UUID.randomUUID();
        UUID reworkedActionId = UUID.randomUUID();
        insertChange(matchingChangeId, "CHG-202605-0001", "Expired change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-24T07:00:00Z"));
        insertChange(freshChangeId, "CHG-202605-0002", "Fresh change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T07:00:00Z"));
        insertChange(decidedChangeId, "CHG-202605-0003", "Decided change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-24T07:00:00Z"));
        insertChange(wrongStatusChangeId, "CHG-202605-0004", "Wrong status change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-24T07:00:00Z"));
        insertChange(reworkedChangeId, "CHG-202605-0005", "Reworked change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-24T07:00:00Z"));
        insertAction(matchingActionId, matchingChangeId, "Expired action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-24T07:10:00Z"));
        insertAction(freshActionId, freshChangeId, "Fresh action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T07:10:00Z"));
        insertAction(decidedActionId, decidedChangeId, "Decided action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-24T07:10:00Z"));
        insertAction(wrongStatusActionId, wrongStatusChangeId, "Wrong status action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-24T07:10:00Z"));
        insertAction(reworkedActionId, reworkedChangeId, "Reworked action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-24T07:10:00Z"));
        insertReviewAssignment(UUID.randomUUID(), matchingActionId, "team-lead-1",
                Instant.parse("2026-05-23T08:00:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), freshActionId, "team-lead-1",
                Instant.parse("2026-05-25T08:00:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), decidedActionId, "team-lead-1",
                Instant.parse("2026-05-23T08:00:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-23T09:00:00Z"));
        insertReviewAssignment(UUID.randomUUID(), wrongStatusActionId, "team-lead-1",
                Instant.parse("2026-05-23T08:00:00Z"), null, null);
        UUID supersededAssignmentId = UUID.randomUUID();
        insertReviewAssignment(supersededAssignmentId, reworkedActionId, "team-lead-rework",
                Instant.parse("2026-05-23T08:00:00Z"), null, null);
        insertReviewAssignment(UUID.randomUUID(), reworkedActionId, "team-lead-rework",
                Instant.parse("2026-05-25T08:00:00Z"), supersededAssignmentId, null, null);

        List<ExpiredAssignment> assignments = adapter.findExpiredAssignments(cutoff);

        assertThat(assignments).containsExactly(
                new ExpiredAssignment(matchingChangeId, matchingActionId, "team-lead-1"));
    }
}
