package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidEntityStateTransitionException;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity: ReviewAssignment — tracks a team lead's assignment to and decision on an Action.
 * Mutable by design: the decision is recorded after assignment.
 *
 * @author SAADEN Yassin
 */
public final class ReviewAssignment {

    private final UUID id;
    private final TeamLeadId teamLeadId;
    private final Instant assignedAt;
    private final PreviousAssignmentId previousAssignmentId;

    private ReviewDecision reviewDecision;
    private Instant reviewedAt;         // null until decision is recorded
    private String justification;       // null until decision is recorded

    private ReviewAssignment(TeamLeadId teamLeadId,
                             PreviousAssignmentId previousAssignmentId) {
        this.id = UUID.randomUUID();
        this.teamLeadId = teamLeadId;
        this.assignedAt = Instant.now();
        this.previousAssignmentId = previousAssignmentId;
        this.reviewDecision = null;
    }

    /**
     * Reconstitution — for infrastructure use only.
     */
    private ReviewAssignment(UUID id,
                             TeamLeadId teamLeadId,
                             Instant assignedAt,
                             PreviousAssignmentId previousAssignmentId,
                             ReviewDecision reviewDecision,
                             Instant reviewedAt,
                             String justification) {
        this.id = id;
        this.teamLeadId = teamLeadId;
        this.assignedAt = assignedAt;
        this.previousAssignmentId = previousAssignmentId;
        this.reviewDecision = reviewDecision;
        this.reviewedAt = reviewedAt;
        this.justification = justification;
    }

    /** Creates a pending assignment. */
    public static ReviewAssignment create(TeamLeadId teamLeadId) {
        return new ReviewAssignment(teamLeadId, null);
    }

    /** Creates a successor assignment. */
    public static ReviewAssignment createReplacement(TeamLeadId teamLeadId,
                                                     PreviousAssignmentId previousAssignmentId) {
        return new ReviewAssignment(teamLeadId, previousAssignmentId);
    }

    /** Reconstitutes the complete persisted assignment state without changing it. */
    public static ReviewAssignment reconstitute(UUID id,
                                                TeamLeadId teamLeadId,
                                                Instant assignedAt,
                                                PreviousAssignmentId previousAssignmentId,
                                                ReviewDecision reviewDecision,
                                                Instant reviewedAt,
                                                String justification) {
        return new ReviewAssignment(
                id,
                teamLeadId,
                assignedAt,
                previousAssignmentId,
                reviewDecision,
                reviewedAt,
                justification);
    }

    // -------------------------------------------------------------------------

    /**
     * Record the team lead's review decision. Idempotent guard prevents double-recording.
     */
    void recordDecision(ReviewDecision decision, String justification) {
        if (this.reviewDecision != null)
            throw new InvalidEntityStateTransitionException(
                    "Decision already recorded for team lead id =" + teamLeadId
                            + ". Current status: " + this.reviewDecision);
        if (decision == null)
            throw new InvalidEntityStateTransitionException("Cannot explicitly record a null decision.");
        this.reviewDecision = decision;
        this.reviewedAt = Instant.now();
        this.justification = justification;
    }


    // -------------------------------------------------------------------------
    // Getters
    // -------------------------------------------------------------------------

    /**
     * Returns the assignment identifier.
     *
     * @return assignment identifier
     */
    public UUID getId() {
        return id;
    }

    /**
     * Returns the assigned Team Lead identifier.
     *
     * @return Team Lead identifier
     */
    public TeamLeadId getTeamLeadId() {
        return teamLeadId;
    }

    /**
     * Returns when the assignment was created.
     *
     * @return assignment timestamp
     */
    public Instant getAssignedAt() {
        return assignedAt;
    }

    /**
     * Returns the assignment superseded by this review attempt.
     *
     * @return previous assignment identifier, or {@code null} for an initial assignment
     */
    public PreviousAssignmentId getPreviousAssignmentId() {
        return previousAssignmentId;
    }

    /**
     * Indicates whether this assignment is still waiting for a decision.
     *
     * @return {@code true} if no decision has been recorded
     */
    public boolean isPending() {
        return this.reviewDecision == null;
    }

    /**
     * Returns the recorded review decision.
     *
     * @return decision, or {@code null} when pending
     */
    public ReviewDecision getDecisionStatus() {
        return reviewDecision;
    }

    /**
     * Returns when the decision was recorded.
     *
     * @return review timestamp, or {@code null} when pending
     */
    public Instant getReviewedAt() {
        return reviewedAt;
    }

    /**
     * Returns the decision justification.
     *
     * @return justification, or {@code null} when pending
     */
    public String getJustification() {
        return justification;
    }
}
