package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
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
                .hasMessageContaining("already has an active assignment");
    }

    @Test
    void given_empty_collection_when_queried_then_it_has_no_assignments() {
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();

        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.size()).isZero();
        assertThat(collection.toUnmodifiableList()).isEmpty();
    }

    @Test
    void given_closed_assignment_when_same_team_lead_gets_successor_then_assignment_is_allowed() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        ReviewAssignment closed = ReviewAssignment.reconstitute(
                UUID.randomUUID(),
                teamLeadId,
                REVIEWED_AT,
                null,
                ReviewDecision.REJECTED,
                REVIEWED_AT,
                "Rejected"
        );
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(closed));

        collection.add(ReviewAssignment.createReplacement(
                teamLeadId, PreviousAssignmentId.of(closed.getId())));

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
                .hasMessageContaining("more than one active assignment");
    }

    @Test
    void given_persisted_assignments_with_duplicate_id_when_reconstituted_then_duplicate_is_rejected() {
        UUID assignmentId = UUID.randomUUID();
        ReviewAssignment first = ReviewAssignment.reconstitute(
                assignmentId, TeamLeadId.of("team-lead-1"), REVIEWED_AT, null,
                ReviewDecision.APPROVED, REVIEWED_AT, "Approved");
        ReviewAssignment duplicate = ReviewAssignment.reconstitute(
                assignmentId, TeamLeadId.of("team-lead-2"), REVIEWED_AT, null,
                ReviewDecision.REJECTED, REVIEWED_AT, "Rejected");

        assertThatThrownBy(() -> ReviewAssignmentCollection.of(List.of(first, duplicate)))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("ReviewAssignment");
    }

    @Test
    void given_pending_assignment_superseded_for_rework_when_reconstituted_then_only_successor_is_pending() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        ReviewAssignment original = ReviewAssignment.create(teamLeadId);
        ReviewAssignment successor = ReviewAssignment.createReplacement(
                teamLeadId, PreviousAssignmentId.of(original.getId()));

        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(
                List.of(original, successor));

        assertThat(collection.findPendingByTeamLeadId(teamLeadId)).contains(successor);
        assertThat(collection.activeAssignments()).containsExactly(successor);
        assertThat(collection.toUnmodifiableList()).containsExactly(original, successor);
    }

    @Test
    void given_closed_assignment_when_replacement_is_added_then_lineage_is_preserved() {
        TeamLeadId originalLead = TeamLeadId.of("team-lead-1");
        TeamLeadId replacementLead = TeamLeadId.of("team-lead-2");
        ReviewAssignment original = ReviewAssignment.reconstitute(
                UUID.randomUUID(), originalLead, REVIEWED_AT, null,
                ReviewDecision.REJECTED, REVIEWED_AT, "Rejected");
        ReviewAssignment replacement = ReviewAssignment.createReplacement(
                replacementLead, PreviousAssignmentId.of(original.getId()));
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(original));

        collection.add(replacement);

        assertThat(replacement.getPreviousAssignmentId().value()).isEqualTo(original.getId());
        assertThat(collection.toUnmodifiableList()).containsExactly(original, replacement);
        assertThat(collection.findPendingByTeamLeadId(replacementLead)).contains(replacement);
    }

    @Test
    void given_assignment_already_replaced_when_second_replacement_is_added_then_duplicate_is_rejected() {
        ReviewAssignment original = ReviewAssignment.reconstitute(
                UUID.randomUUID(), TeamLeadId.of("team-lead-1"), REVIEWED_AT, null,
                ReviewDecision.REJECTED, REVIEWED_AT, "Rejected");
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(original));
        collection.add(ReviewAssignment.createReplacement(
                TeamLeadId.of("team-lead-2"), PreviousAssignmentId.of(original.getId())));

        assertThatThrownBy(() -> collection.add(ReviewAssignment.createReplacement(
                TeamLeadId.of("team-lead-3"), PreviousAssignmentId.of(original.getId()))))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("already been replaced");
    }

    @Test
    void given_replacement_references_another_action_when_added_then_invalid_value_object_is_thrown() {
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        ReviewAssignment replacement = ReviewAssignment.createReplacement(
                TeamLeadId.of("team-lead-2"), PreviousAssignmentId.of(UUID.randomUUID()));

        assertThatThrownBy(() -> collection.add(replacement))
                .isInstanceOf(InvalidAssignmentStateException.class)
                .hasMessageContaining("does not belong to this Action");
    }

    @Test
    void given_null_list_when_reconstituted_then_invalid_value_object_is_thrown() {
        assertThatThrownBy(() -> ReviewAssignmentCollection.of(null))
                .isInstanceOf(org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException.class);
    }

    @Test
    void given_null_assignment_when_added_then_invalid_value_object_is_thrown() {
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        assertThatThrownBy(() -> collection.add(null))
                .isInstanceOf(org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException.class);
    }

    @Test
    void given_reconstituted_assignment_with_unknown_previous_id_then_invalid_assignment_state_is_thrown() {
        ReviewAssignment invalid = ReviewAssignment.reconstitute(
                UUID.randomUUID(), TeamLeadId.of("team-lead-1"), REVIEWED_AT,
                PreviousAssignmentId.of(UUID.randomUUID()), null, null, null);

        assertThatThrownBy(() -> ReviewAssignmentCollection.of(List.of(invalid)))
                .isInstanceOf(InvalidAssignmentStateException.class)
                .hasMessageContaining("does not belong to this Action");
    }

    @Test
    void given_reconstituted_assignments_with_two_replacements_for_same_id_then_duplicate_entity_is_thrown() {
        UUID originalId = UUID.randomUUID();
        ReviewAssignment original = ReviewAssignment.reconstitute(
                originalId, TeamLeadId.of("team-lead-1"), REVIEWED_AT, null,
                ReviewDecision.REJECTED, REVIEWED_AT, "Rejected");
        ReviewAssignment r1 = ReviewAssignment.reconstitute(
                UUID.randomUUID(), TeamLeadId.of("team-lead-2"), REVIEWED_AT,
                PreviousAssignmentId.of(originalId), null, null, null);
        ReviewAssignment r2 = ReviewAssignment.reconstitute(
                UUID.randomUUID(), TeamLeadId.of("team-lead-3"), REVIEWED_AT,
                PreviousAssignmentId.of(originalId), null, null, null);

        assertThatThrownBy(() -> ReviewAssignmentCollection.of(List.of(original, r1, r2)))
                .isInstanceOf(DuplicateEntityException.class)
                .hasMessageContaining("has more than one replacement");
    }

    @Test
    void given_pending_assignment_when_unassigned_then_it_is_removed_from_pending_index_and_history() {
        TeamLeadId teamLeadId = TeamLeadId.of("team-lead-1");
        ReviewAssignment assignment = ReviewAssignment.create(teamLeadId);
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        collection.add(assignment);

        List<ReviewAssignment> removed = collection.removePendingAssignments(teamLeadId);

        assertThat(removed).containsExactly(assignment);
        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.findPendingByTeamLeadId(teamLeadId)).isEmpty();
    }

    @Test
    void given_bulk_pending_assignments_when_unassigned_then_all_are_removed() {
        TeamLeadId lead1 = TeamLeadId.of("team-lead-1");
        TeamLeadId lead2 = TeamLeadId.of("team-lead-2");
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.empty();
        collection.add(ReviewAssignment.create(lead1));
        collection.add(ReviewAssignment.create(lead2));

        List<ReviewAssignment> removed = collection.removePendingAssignments(lead1, lead2);

        assertThat(removed).hasSize(2);
        assertThat(collection.isEmpty()).isTrue();
        assertThat(collection.findPendingByTeamLeadId(lead1)).isEmpty();
        assertThat(collection.findPendingByTeamLeadId(lead2)).isEmpty();
    }

    @Test
    void given_decided_assignment_when_unassigned_then_invalid_assignment_state_exception_is_thrown() {
        TeamLeadId lead = TeamLeadId.of("team-lead-1");
        ReviewAssignment closed = ReviewAssignment.reconstitute(
                UUID.randomUUID(), lead, REVIEWED_AT, null,
                ReviewDecision.APPROVED, REVIEWED_AT, "Approved");
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(closed));

        assertThatThrownBy(() -> collection.removePendingAssignments(lead))
                .isInstanceOf(InvalidAssignmentStateException.class)
                .hasMessageContaining("no pending assignment found");
    }

    @Test
    void given_replacement_assignment_when_unassigned_then_previous_can_be_replaced_again() {
        TeamLeadId originalLead = TeamLeadId.of("team-lead-1");
        TeamLeadId replacementLead = TeamLeadId.of("team-lead-2");
        TeamLeadId nextReplacementLead = TeamLeadId.of("team-lead-3");
        ReviewAssignment original = ReviewAssignment.reconstitute(
                UUID.randomUUID(), originalLead, REVIEWED_AT, null,
                ReviewDecision.REJECTED, REVIEWED_AT, "Rejected");
        ReviewAssignmentCollection collection = ReviewAssignmentCollection.of(List.of(original));

        ReviewAssignment replacement = ReviewAssignment.createReplacement(
                replacementLead, PreviousAssignmentId.of(original.getId()));
        collection.add(replacement);

        collection.removePendingAssignments(replacementLead);

        // Can now replace the original rejected assignment again
        ReviewAssignment nextReplacement = ReviewAssignment.createReplacement(
                nextReplacementLead, PreviousAssignmentId.of(original.getId()));
        collection.add(nextReplacement);

        assertThat(collection.findPendingByTeamLeadId(nextReplacementLead)).contains(nextReplacement);
    }
}
