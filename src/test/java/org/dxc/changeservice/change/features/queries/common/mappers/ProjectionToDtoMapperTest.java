package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.common.dtos.ActionSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.common.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.common.projections.ReviewAssignmentSummaryProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Projection to DTO mappers")
class ProjectionToDtoMapperTest {

    @Test
    void given_change_summary_projection_when_mapped_then_all_fields_are_copied_to_response() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-25T08:00:00Z");
        Instant submittedAt = Instant.parse("2026-05-25T09:00:00Z");
        ChangeSummaryProjection projection = new TestChangeSummaryProjection(
                id, "CHG-202605-0001", "Change title", ChangeStatus.OUTSOURCING_REVIEW,
                RiskLevel.HIGH, 12, "change-lead-1", createdAt, submittedAt, 2, 1);

        ChangeSummaryResponse response = ChangeProjectionToDto.toSummaryResponse(projection);

        assertThat(response.id()).isEqualTo(id);
        assertThat(response.key()).isEqualTo("CHG-202605-0001");
        assertThat(response.status()).isEqualTo("OUTSOURCING_REVIEW");
        assertThat(response.riskLevel()).isEqualTo("HIGH");
        assertThat(response.actionCount()).isEqualTo(2);
        assertThat(response.attachmentCount()).isEqualTo(1);
    }

    @Test
    void given_action_summary_projection_when_mapped_then_all_fields_are_copied_to_response() {
        UUID actionId = UUID.randomUUID();
        UUID changeId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-25T08:00:00Z");
        ActionSummaryProjection projection = new TestActionSummaryProjection(
                actionId, "Action title", ActionStatus.IN_REVIEW, changeId,
                "CHG-202605-0001", "Change title", createdAt, 3, 1, 1, 1, 0);

        ActionSummaryResponse response = ActionProjectionToDto.toSummaryResponse(projection);

        assertThat(response.id()).isEqualTo(actionId);
        assertThat(response.status()).isEqualTo("IN_REVIEW");
        assertThat(response.changeId()).isEqualTo(changeId);
        assertThat(response.assignmentCount()).isEqualTo(3);
        assertThat(response.pendingAssignmentCount()).isEqualTo(1);
    }

    @Test
    void given_review_assignment_projection_with_decision_when_mapped_then_response_is_not_pending() {
        UUID assignmentId = UUID.randomUUID();
        Instant assignedAt = Instant.parse("2026-05-25T08:00:00Z");
        Instant reviewedAt = Instant.parse("2026-05-25T09:00:00Z");
        ReviewAssignmentSummaryProjection projection = new TestReviewAssignmentSummaryProjection(
                assignmentId, null, true, UUID.randomUUID(), "Action title", UUID.randomUUID(),
                "CHG-202605-0001", "team-lead-1", assignedAt, ReviewDecision.APPROVED,
                reviewedAt, "Approved");

        ReviewAssignmentSummaryResponse response = ReviewAssignmentProjectionToDto.toSummaryResponse(projection);

        assertThat(response.id()).isEqualTo(assignmentId);
        assertThat(response.decision()).isEqualTo("APPROVED");
        assertThat(response.isPending()).isFalse();
    }

    @Test
    void given_review_assignment_projection_without_decision_when_mapped_then_response_is_pending() {
        ReviewAssignmentSummaryProjection projection = new TestReviewAssignmentSummaryProjection(
                UUID.randomUUID(), null, true, UUID.randomUUID(), "Action title", UUID.randomUUID(),
                "CHG-202605-0001", "team-lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                null, null, null);

        ReviewAssignmentSummaryResponse response = ReviewAssignmentProjectionToDto.toSummaryResponse(projection);

        assertThat(response.decision()).isNull();
        assertThat(response.isPending()).isTrue();
    }

    private record TestChangeSummaryProjection(
            UUID id,
            String changeKey,
            String title,
            ChangeStatus status,
            RiskLevel riskLevel,
            int riskScore,
            String changeLeadId,
            Instant createdAt,
            Instant submittedAt,
            long actionCount,
            long attachmentCount
    ) implements ChangeSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTitle() { return title; }
        @Override public ChangeStatus getStatus() { return status; }
        @Override public RiskLevel getRiskLevel() { return riskLevel; }
        @Override public int getRiskScore() { return riskScore; }
        @Override public String getChangeLeadId() { return changeLeadId; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public Instant getSubmittedAt() { return submittedAt; }
        @Override public long getActionCount() { return actionCount; }
        @Override public long getAttachmentCount() { return attachmentCount; }
    }

    private record TestActionSummaryProjection(
            UUID id,
            String title,
            ActionStatus status,
            UUID changeId,
            String changeKey,
            String changeTitle,
            Instant createdAt,
            long assignmentCount,
            long pendingAssignmentCount,
            long approvedCount,
            long reworkRequestedCount,
            long replacementRequiredCount
    ) implements ActionSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public String getTitle() { return title; }
        @Override public ActionStatus getStatus() { return status; }
        @Override public UUID getChangeId() { return changeId; }
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getChangeTitle() { return changeTitle; }
        @Override public Instant getCreatedAt() { return createdAt; }
        @Override public long getAssignmentCount() { return assignmentCount; }
        @Override public long getPendingAssignmentCount() { return pendingAssignmentCount; }
        @Override public long getApprovedCount() { return approvedCount; }
        @Override public long getReworkRequestedCount() { return reworkRequestedCount; }
        @Override public long getReplacementRequiredCount() { return replacementRequiredCount; }
    }

    private record TestReviewAssignmentSummaryProjection(
            UUID id,
            UUID previousAssignmentId,
            boolean active,
            UUID actionId,
            String actionTitle,
            UUID changeId,
            String changeKey,
            String teamLeadId,
            Instant assignedAt,
            ReviewDecision reviewDecision,
            Instant reviewedAt,
            String justification
    ) implements ReviewAssignmentSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public UUID getPreviousAssignmentId() { return previousAssignmentId; }
        @Override public boolean getActive() { return active; }
        @Override public UUID getActionId() { return actionId; }
        @Override public String getActionTitle() { return actionTitle; }
        @Override public UUID getChangeId() { return changeId; }
        @Override public String getChangeKey() { return changeKey; }
        @Override public String getTeamLeadId() { return teamLeadId; }
        @Override public Instant getAssignedAt() { return assignedAt; }
        @Override public ReviewDecision getReviewDecision() { return reviewDecision; }
        @Override public Instant getReviewedAt() { return reviewedAt; }
        @Override public String getJustification() { return justification; }
    }
}
