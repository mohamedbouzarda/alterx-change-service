package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.seedwork.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * First-class collection for {@link ReviewAssignment} history.
 * <p>
 * Enforces:
 * <ul>
 *   <li>A Team Lead who already has a pending assignment on this Action cannot
 *       be assigned again.</li>
 *   <li>A Team Lead with a closed assignment can be reassigned as part of an
 *       intentional rework cycle.</li>
 * </ul>
 * <p>
 * Optimization: dual-structure approach.
 * <ul>
 *   <li>{@code assignments}: full insertion-ordered assignment history.</li>
 *   <li>{@code pendingIndex}: current pending assignment by Team Lead.</li>
 * </ul>
 * <p>
 * Operation costs:
 * <ul>
 *   <li>{@link #add(ReviewAssignment)}: O(1) pending check.</li>
 *   <li>{@link #findPendingByTeamLeadId(TeamLeadId)}: O(1) map lookup.</li>
 *   <li>{@link #clearPending(TeamLeadId)}: O(1) map removal.</li>
 *   <li>{@link #toUnmodifiableList()}: O(n) defensive read view.</li>
 * </ul>
 * <p>
 * Index contract: {@code Action} must call {@link #clearPending(TeamLeadId)}
 * immediately after recording a decision on any assignment. This keeps the
 * index consistent.
 *
 * @author SAADEN Yassin
 */
public final class ReviewAssignmentCollection {

    /**
     * Full assignment history — preserves insertion order for audit purposes.
     */
    private final List<ReviewAssignment> assignments;

    /**
     * Secondary index: teamLeadId → their currently Pending assignment.
     * An entry exists here if and only if that team lead has an open (Pending) assignment.
     * Cleared explicitly via clearPending() when Action records a decision.
     */
    private final Map<TeamLeadId, ReviewAssignment> pendingIndex;

    private ReviewAssignmentCollection(List<ReviewAssignment> assignments,
                                       Map<TeamLeadId, ReviewAssignment> pendingIndex) {
        this.assignments = assignments;
        this.pendingIndex = pendingIndex;
    }

    /**
     * Creates an empty assignment collection.
     *
     * @return empty collection
     */
    public static ReviewAssignmentCollection empty() {
        return new ReviewAssignmentCollection(new ArrayList<>(), new HashMap<>());
    }

    /**
     * Reconstitution factory — rebuilds the pending index from the provided list.
     * Called exclusively by the infrastructure mapper.
     */
    public static ReviewAssignmentCollection of(List<ReviewAssignment> assignments) {
        if (assignments == null) {
            throw new InvalidValueObjectException(
                    "Assignment list must not be null.");
        }
        List<ReviewAssignment> copy = new ArrayList<>(assignments);
        Map<TeamLeadId, ReviewAssignment> index = new HashMap<>();

        for (ReviewAssignment assignment : copy) {
            if (assignment.isPending()) {
                TeamLeadId teamLeadId = assignment.getTeamLeadId();

                if (index.containsKey(teamLeadId)) {
                    throw new DuplicateEntityException(
                            "Invalid persisted state: team lead [" + teamLeadId +
                                    "] has more than one pending assignment on the same Action."
                    );
                }

                index.put(teamLeadId, assignment);
            }
        }
        return new ReviewAssignmentCollection(copy, index);
    }

    // -------------------------------------------------------------------------
    // Mutation
    // -------------------------------------------------------------------------

    /**
     * Adds a new assignment.
     * <p>
     * O(1) duplicate guard via pendingIndex.
     * Throws DuplicateEntityException if the team lead already has a Pending assignment.
     */
    public void add(ReviewAssignment assignment) {
        if (assignment == null) throw new InvalidValueObjectException(
                "ReviewAssignment assignment must not be null.");
        TeamLeadId teamLeadId = assignment.getTeamLeadId();
        if (pendingIndex.containsKey(teamLeadId)) throw new DuplicateEntityException(
                "Team lead [" + teamLeadId.value() + "] already has a Pending "
                        + "assignment on this Action and cannot be assigned again until a "
                        + "decision is recorded.");
        assignments.add(assignment);
        pendingIndex.put(assignment.getTeamLeadId(), assignment);
    }


    /**
     * Removes the pending index entry for this team lead.
     * <p>
     * MUST be called by Action immediately after recording any decision
     * (recordTeamLeadDecision, autoRejectTimeoutAssignment).
     * The assignment remains in the history list — only the index entry is cleared.
     * <p>
     * O(1).
     */
    public void clearPending(TeamLeadId teamLeadId) {
        pendingIndex.remove(teamLeadId);
    }

    // -------------------------------------------------------------------------
    // Query
    // -------------------------------------------------------------------------

    /**
     * O(1) lookup via pending index.
     * Previously O(n) stream filter.
     */
    public Optional<ReviewAssignment> findPendingByTeamLeadId(TeamLeadId teamLeadId) {
        return Optional.ofNullable(pendingIndex.get(teamLeadId));
    }


    /**
     * Returns an immutable view of the full assignment history.
     *
     * @return assignment history
     */
    public List<ReviewAssignment> toUnmodifiableList() {
        return Collections.unmodifiableList(assignments);
    }

    /**
     * Returns the number of assignments in the history.
     *
     * @return assignment count
     */
    public int size() {
        return assignments.size();
    }

    /**
     * Indicates whether the assignment history is empty.
     *
     * @return {@code true} when empty
     */
    public boolean isEmpty() {
        return assignments.isEmpty();
    }
}
