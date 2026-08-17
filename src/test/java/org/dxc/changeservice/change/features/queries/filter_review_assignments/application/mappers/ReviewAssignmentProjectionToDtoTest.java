package org.dxc.changeservice.change.features.queries.filter_review_assignments.application.mappers;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Review-assignment projection mapper")
class ReviewAssignmentProjectionToDtoTest {

    @Test
    void given_review_assignment_projection_with_decision_when_mapped_then_response_is_not_pending() {
        UUID assignmentId = UUID.randomUUID();
        ReviewAssignmentSummaryResponse response = ReviewAssignmentProjectionToDto.toSummaryResponse(
                new TestReviewAssignmentSummaryProjection(
                        assignmentId, null, true, "team-lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                        ReviewDecision.APPROVED, Instant.parse("2026-05-25T09:00:00Z"), "Approved"));

        assertThat(response.id()).isEqualTo(assignmentId);
        assertThat(response.decision()).isEqualTo("APPROVED");
        assertThat(response.isPending()).isFalse();
    }

    @Test
    void given_review_assignment_projection_without_decision_when_mapped_then_response_is_pending() {
        ReviewAssignmentSummaryResponse response = ReviewAssignmentProjectionToDto.toSummaryResponse(
                new TestReviewAssignmentSummaryProjection(
                        UUID.randomUUID(), null, true, "team-lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                        null, null, null));

        assertThat(response.decision()).isNull();
        assertThat(response.isPending()).isTrue();
    }

    private record TestReviewAssignmentSummaryProjection(
            UUID id, UUID previousAssignmentId, boolean active, String teamLeadId,
            Instant assignedAt, ReviewDecision reviewDecision, Instant reviewedAt,
            String justification
    ) implements ReviewAssignmentSummaryProjection {
        @Override public UUID getId() { return id; }
        @Override public UUID getPreviousAssignmentId() { return previousAssignmentId; }
        @Override public boolean getActive() { return active; }
        @Override public String getTeamLeadId() { return teamLeadId; }
        @Override public Instant getAssignedAt() { return assignedAt; }
        @Override public ReviewDecision getReviewDecision() { return reviewDecision; }
        @Override public Instant getReviewedAt() { return reviewedAt; }
        @Override public String getJustification() { return justification; }
    }
}
