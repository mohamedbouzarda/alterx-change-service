package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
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

@DisplayName("FilterReviewAssignmentsJpa persistence adapter")
@Import(FilterReviewAssignmentsJpa.class)
class FilterReviewAssignmentsJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private FilterReviewAssignmentsJpa adapter;

    @Test
    void given_review_assignment_filter_when_filtering_then_predicate_and_projection_are_applied() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID matchingAssignmentId = UUID.randomUUID();
        UUID decidedAssignmentId = UUID.randomUUID();
        UUID otherTeamAssignmentId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0001", "Parent change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(actionId, changeId, "Review action", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        insertReviewAssignment(matchingAssignmentId, actionId, "team-lead-1",
                Instant.parse("2026-05-25T10:00:00Z"), null, null);
        insertReviewAssignment(decidedAssignmentId, actionId, "team-lead-1",
                Instant.parse("2026-05-25T09:00:00Z"), ReviewDecision.APPROVED,
                Instant.parse("2026-05-25T09:30:00Z"));
        insertReviewAssignment(otherTeamAssignmentId, actionId, "team-lead-2",
                Instant.parse("2026-05-25T08:00:00Z"), null, null);

        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .changeId(changeId)
                .teamLeadId("team-lead-1")
                .isPending(true)
                .assignedAfter(Instant.parse("2026-05-25T09:30:00Z"))
                .build();

        PageResult<ReviewAssignmentSummaryProjection> result = adapter.filter(filter, PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.content()).singleElement()
                .satisfies(summary -> {
                    assertThat(summary.getId()).isEqualTo(matchingAssignmentId);
                    assertThat(summary.getActionId()).isEqualTo(actionId);
                    assertThat(summary.getChangeId()).isEqualTo(changeId);
                    assertThat(summary.getTeamLeadId()).isEqualTo("team-lead-1");
                    assertThat(summary.getReviewDecision()).isNull();
                });
    }
}
