package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.seedwork.domain.exceptions.DuplicateEntityException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ReviewAssignmentCollection value object")
class ReviewAssignmentCollectionTest {

    private static final Instant REVIEWED_AT = Instant.parse("2026-06-15T00:00:00Z");

    @Test
    void given_pending_assignment_when_same_team_lead_is_added_again_then_duplicate_entity_exception_is_thrown() {
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        collection.add(ReviewAssignment.create(teamLeadId));
        ReviewAssignment duplicate = ReviewAssignment.create(teamLeadId);

        assertThatThrownBy(() -> collection.add(duplicate))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("already has a Pending assignment");
    }

    @Test
    void given_empty_collection_when_queried_then_it_has_no_assignments() {
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();

        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.size()).isZero();
        assertThat(collection.toUnmodifiableList()).isEmpty();
    }

    @Test
    void given_closed_assignment_when_same_team_lead_is_added_again_then_assignment_is_allowed() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        ReviewAssignment closed = ReviewAssignment.reconstitute(
                UUID.randomUUID(),
                teamLeadId,
                REVIEWED_AT,
                ReviewDecision.REJECTED,
                REVIEWED_AT,
                "Rejected"
        );
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(closed));

        collection.add(ReviewAssignment.create(teamLeadId));

        assertThat(collection.size()).isEqualTo(2);
        assertThat(collection.findPendingByTeamLeadId(teamLeadId)).isPresent();
    }

    @Test
    void given_assignment_collection_when_list_view_is_returned_then_it_is_unmodifiable() {
        ReviewAssignment assignment = ReviewAssignment.create(TeamLeadId.of("team-lead-1"));
        ReviewAssignment extra = ReviewAssignment.create(TeamLeadId.of("team-lead-2"));
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(assignment));
        var assignments = collection.toUnmodifiableList();

        assertThat(assignments).containsExactly(assignment);
        assertThatThrownBy(() -> assignments.add(extra))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void given_pending_assignment_when_pending_index_is_cleared_then_history_is_preserved_and_pending_lookup_is_empty() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        ReviewAssignment assignment = ReviewAssignment.create(teamLeadId);
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        collection.add(assignment);

        collection.clearPending(teamLeadId);

        assertThat(collection.toUnmodifiableList()).containsExactly(assignment);
        assertThat(collection.findPendingByTeamLeadId(teamLeadId)).isEmpty();
        assertThat(collection.size()).isEqualTo(1);
        assertThat(collection.isEmpty()).isFalse();
    }

    @Test
    void given_persisted_assignments_with_two_pending_for_same_team_lead_when_reconstituted_then_duplicate_entity_exception_is_thrown() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        List<ReviewAssignment> assignments = List.of(
                ReviewAssignment.create(teamLeadId),
                ReviewAssignment.create(teamLeadId)
        );

        assertThatThrownBy(() -> ReviewAssignmentCollection.of(assignments))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("more than one pending assignment");
    }
}
