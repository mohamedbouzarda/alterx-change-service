package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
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
    private final TeamLeadId teamLeadId;   // cross-service reference to User Identity Service
    private final Instant assignedAt;

    private ReviewDecision reviewDecision;
    private Instant reviewedAt;         // null until decision is recorded
    private String justification;       // null until decision is recorded

    private ReviewAssignment(TeamLeadId teamLeadId) {
        this.id = UUID.randomUUID();
        this.teamLeadId = teamLeadId;
        this.assignedAt = Instant.now();
        this.reviewDecision = null;
    }

    /**
     * Reconstitution — for infrastructure use only.
     */
    private ReviewAssignment(UUID id,
                             TeamLeadId teamLeadId,
                             Instant assignedAt,
                             ReviewDecision reviewDecision,
                             Instant reviewedAt,
                             String justification) {
        this.id = id;
        this.teamLeadId = teamLeadId;
        this.assignedAt = assignedAt;
        this.reviewDecision = reviewDecision;
        this.reviewedAt = reviewedAt;
        this.justification = justification;
    }

    /**
     * Creates a pending review assignment for a Team Lead.
     *
     * @param teamLeadId assigned Team Lead identifier
     * @return pending review assignment
     */
    public static ReviewAssignment create(TeamLeadId teamLeadId) {
        return new ReviewAssignment(teamLeadId);
    }

    /**
     * Reconstitutes a review assignment from persistence without changing state.
     *
     * @param id assignment identifier
     * @param teamLeadId assigned Team Lead identifier
     * @param assignedAt assignment timestamp
     * @param reviewDecision recorded decision, or {@code null} if pending
     * @param reviewedAt review timestamp, or {@code null} if pending
     * @param justification decision justification, or {@code null} if pending
     * @return reconstituted assignment
     */
    public static ReviewAssignment reconstitute(UUID id,
                                                TeamLeadId teamLeadId,
                                                Instant assignedAt,
                                                ReviewDecision reviewDecision,
                                                Instant reviewedAt,
                                                String justification) {
        return new ReviewAssignment(
                id,
                teamLeadId,
                assignedAt,
                reviewDecision,
                reviewedAt,
                justification);
    }

    // -------------------------------------------------------------------------
    // Domain methods
    // -------------------------------------------------------------------------

    /**
     * Record the team lead's review decision. Idempotent guard prevents double-recording.
     */
    void recordDecision(ReviewDecision decision, String justification) {
        if (this.reviewDecision != null) {
            throw new InvalidEntityStateTransitionException(
                    "Decision already recorded for team lead id =" + teamLeadId
                            + ". Current status: " + this.reviewDecision);
        }
        if (decision == null) {
            throw new InvalidEntityStateTransitionException("Cannot explicitly record a null decision.");
        }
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
