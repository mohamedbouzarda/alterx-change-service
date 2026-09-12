package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.exceptions.InvalidAssignmentStateException;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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
 * The collection keeps the complete audit history plus indexes used to locate
 * pending assignments and replacement links.
 * <p>
 * Index contract: {@code Action} must call {@link #clearPending(TeamLeadId)}
 * immediately after recording a decision on any assignment. This keeps the
 * index consistent.
 *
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

    /** Previous assignment ID to its single replacing assignment. */
    private final Map<PreviousAssignmentId, ReviewAssignment> replacementIndex;

    private ReviewAssignmentCollection(List<ReviewAssignment> assignments,
                                       Map<TeamLeadId, ReviewAssignment> pendingIndex,
                                       Map<PreviousAssignmentId, ReviewAssignment> replacementIndex) {
        this.assignments = assignments;
        this.pendingIndex = pendingIndex;
        this.replacementIndex = replacementIndex;
    }

    /**
     * Creates an empty assignment collection.
     *
     * @return empty collection
     */
    public static ReviewAssignmentCollection empty() {
        return new ReviewAssignmentCollection(new ArrayList<>(), new HashMap<>(), new HashMap<>());
    }

    /**
     * Reconstitution factory — rebuilds the pending index from the provided list.
     * Called exclusively by the infrastructure mapper.
     */
    public static ReviewAssignmentCollection of(List<ReviewAssignment> assignments) {
        requireAssignmentList(assignments);
        List<ReviewAssignment> copy = new ArrayList<>(assignments);
        Set<UUID> assignmentIds = collectUniqueAssignmentIds(copy);
        Map<PreviousAssignmentId, ReviewAssignment> replacements =
                buildReplacementIndex(copy, assignmentIds);
        List<ReviewAssignment> active = activeAssignmentsFrom(copy, replacements);
        validateUniqueActiveTeamLeads(active);
        return new ReviewAssignmentCollection(copy, pendingIndexFrom(active), replacements);
    }

    // -------------------------------------------------------------------------
    // Mutation
    // -------------------------------------------------------------------------

    /**
     * Adds a new assignment.
     * <p>
     * All validation completes before the history and indexes are mutated.
     */
    public void add(ReviewAssignment assignment) {
        requireAssignment(assignment);
        PreviousAssignmentId previousAssignmentId = assignment.getPreviousAssignmentId();
        requireTeamLeadAvailable(assignment.getTeamLeadId(), previousAssignmentId);
        validatePreviousAssignment(previousAssignmentId);
        assignments.add(assignment);
        pendingIndex.put(assignment.getTeamLeadId(), assignment);
        indexReplacement(previousAssignmentId, assignment);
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

    /**
     * Removes pending assignments for the given team leads (unassignment rollback).
     * <p>
     * Only pending assignments may be removed. Attempting to remove an assignment
     * that has already recorded a decision or does not exist throws {@link InvalidAssignmentStateException}.
     * All validation happens before mutating history or indexes to maintain atomicity.
     *
     * @param teamLeadIds team leads to unassign
     * @return unassigned review assignments
     */
    public List<ReviewAssignment> removePendingAssignments(TeamLeadId... teamLeadIds) {
        if (teamLeadIds == null || teamLeadIds.length == 0)
            throw new InvalidValueObjectException("Team lead IDs must not be null or empty.");

        Set<TeamLeadId> seen = new HashSet<>();
        List<ReviewAssignment> toRemove = Arrays.stream(teamLeadIds)
                .map(teamLeadId -> {
                    if (teamLeadId == null)
                        throw new InvalidValueObjectException("Team lead ID must not be null.");
                    if (!seen.add(teamLeadId))
                        throw new InvalidValueObjectException("Duplicate team lead ID in unassign request: " + teamLeadId.value());
                    ReviewAssignment assignment = pendingIndex.get(teamLeadId);
                    if (assignment == null)
                        throw new InvalidAssignmentStateException(
                                "Cannot unassign: no pending assignment found for team lead [" + teamLeadId.value() + "].");
                    return assignment;
                })
                .toList();

        toRemove.forEach(assignment -> {
            pendingIndex.remove(assignment.getTeamLeadId());
            assignments.removeIf(a -> a.getId().equals(assignment.getId()));
            PreviousAssignmentId prev = assignment.getPreviousAssignmentId();
            if (prev != null)
                replacementIndex.remove(prev);
        });
        return toRemove;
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
     * Finds an assignment in this Action's history by its identifier.
     *
     * @param assignmentId assignment identifier
     * @return matching historical assignment, if present
     */
    public Optional<ReviewAssignment> findById(PreviousAssignmentId assignmentId) {
        return assignments.stream()
                .filter(assignment -> assignment.getId().equals(assignmentId.value()))
                .findFirst();
    }

    /** Returns the current leaf assignments, excluding superseded history. */
    public List<ReviewAssignment> activeAssignments() {
        return assignments.stream()
                .filter(assignment -> !replacementIndex.containsKey(
                        PreviousAssignmentId.of(assignment.getId())))
                .toList();
    }

    /** Indicates whether every current assignment approved. */
    public boolean allActiveAssignmentsApproved() {
        List<ReviewAssignment> active = activeAssignments();
        return !active.isEmpty() && active.stream()
                .allMatch(assignment -> assignment.getDecisionStatus() == ReviewDecision.APPROVED);
    }

    /** Indicates whether a current assignment requested content rework. */
    public boolean hasActiveReworkRequest() {
        return activeAssignments().stream()
                .anyMatch(assignment -> assignment.getDecisionStatus() == ReviewDecision.REQUEST_REWORK);
    }

    /** Indicates whether a Team Lead has a current approved assignment. */
    public boolean hasActiveApprovalFor(TeamLeadId teamLeadId) {
        return activeAssignments().stream()
                .anyMatch(assignment -> assignment.getTeamLeadId().equals(teamLeadId)
                        && assignment.getDecisionStatus() == ReviewDecision.APPROVED);
    }

    /** Returns whether the supplied historical assignment is a current leaf. */
    public boolean isActive(UUID assignmentId) {
        return !replacementIndex.containsKey(PreviousAssignmentId.of(assignmentId));
    }

    /** Number of current assignments awaiting a decision. */
    public long pendingActiveCount() {
        return activeAssignments().stream().filter(ReviewAssignment::isPending).count();
    }

    /** Number of current assignments approved for the current revision. */
    public long approvedActiveCount() {
        return activeAssignments().stream()
                .filter(assignment -> assignment.getDecisionStatus() == ReviewDecision.APPROVED)
                .count();
    }

    /** Number of current assignments requesting content changes. */
    public long reworkRequestedActiveCount() {
        return activeAssignments().stream()
                .filter(assignment -> assignment.getDecisionStatus() == ReviewDecision.REQUEST_REWORK)
                .count();
    }

    /** Number of rejected current reviewer slots requiring replacement. */
    public long replacementRequiredCount() {
        return activeAssignments().stream()
                .filter(assignment -> assignment.getDecisionStatus() == ReviewDecision.REJECTED)
                .count();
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

    private static void indexReplacement(ReviewAssignment assignment,
                                         Set<UUID> assignmentIds,
                                         Map<PreviousAssignmentId, ReviewAssignment> replacements) {
        PreviousAssignmentId previousAssignmentId = assignment.getPreviousAssignmentId();
        if (previousAssignmentId == null) return;
        if (!assignmentIds.contains(previousAssignmentId.value()))
            throw new InvalidAssignmentStateException(
                    "Previous assignment [" + previousAssignmentId + "] does not belong to this Action.");
        if (replacements.put(previousAssignmentId, assignment) != null)
            throw new DuplicateEntityException(
                    "Review assignment [" + previousAssignmentId + "] has more than one replacement.");
    }

    private static void requireAssignmentList(List<ReviewAssignment> assignments) {
        if (assignments == null)
            throw new InvalidValueObjectException("Assignment list must not be null.");
    }

    private static void requireAssignment(ReviewAssignment assignment) {
        if (assignment == null)
            throw new InvalidValueObjectException("ReviewAssignment assignment must not be null.");
    }

    private static Set<UUID> collectUniqueAssignmentIds(List<ReviewAssignment> assignments) {
        Set<UUID> assignmentIds = new HashSet<>();
        assignments.forEach(assignment -> addUniqueAssignmentId(assignment, assignmentIds));
        return assignmentIds;
    }

    private static void addUniqueAssignmentId(ReviewAssignment assignment,
                                              Set<UUID> assignmentIds) {
        requireAssignment(assignment);
        if (!assignmentIds.add(assignment.getId()))
            throw new DuplicateEntityException("ReviewAssignment", assignment.getId());
    }

    private static Map<PreviousAssignmentId, ReviewAssignment> buildReplacementIndex(
            List<ReviewAssignment> assignments,
            Set<UUID> assignmentIds) {
        Map<PreviousAssignmentId, ReviewAssignment> replacements = new HashMap<>();
        assignments.forEach(assignment ->
                indexReplacement(assignment, assignmentIds, replacements));
        return replacements;
    }

    private static List<ReviewAssignment> activeAssignmentsFrom(
            List<ReviewAssignment> assignments,
            Map<PreviousAssignmentId, ReviewAssignment> replacements) {
        return assignments.stream()
                .filter(assignment -> !replacements.containsKey(
                        PreviousAssignmentId.of(assignment.getId())))
                .toList();
    }

    private static void validateUniqueActiveTeamLeads(List<ReviewAssignment> active) {
        Set<TeamLeadId> teamLeadIds = new HashSet<>();
        active.forEach(assignment -> addUniqueTeamLeadId(assignment, teamLeadIds));
    }

    private static void addUniqueTeamLeadId(ReviewAssignment assignment,
                                            Set<TeamLeadId> teamLeadIds) {
        if (!teamLeadIds.add(assignment.getTeamLeadId()))
            throw new DuplicateEntityException(
                    "Invalid persisted state: team lead [" + assignment.getTeamLeadId()
                            + "] has more than one active assignment on the same Action.");
    }

    private static Map<TeamLeadId, ReviewAssignment> pendingIndexFrom(
            List<ReviewAssignment> active) {
        Map<TeamLeadId, ReviewAssignment> pending = new HashMap<>();
        active.stream()
                .filter(ReviewAssignment::isPending)
                .forEach(assignment -> pending.put(assignment.getTeamLeadId(), assignment));
        return pending;
    }

    private void requireTeamLeadAvailable(TeamLeadId teamLeadId,
                                          PreviousAssignmentId previousAssignmentId) {
        boolean alreadyActive = activeAssignments().stream()
                .filter(active -> !isReplacedAssignment(active, previousAssignmentId))
                .anyMatch(active -> active.getTeamLeadId().equals(teamLeadId));
        if (alreadyActive)
            throw new DuplicateEntityException(
                    "Team lead [" + teamLeadId.value()
                            + "] already has an active assignment on this Action.");
    }

    private boolean isReplacedAssignment(ReviewAssignment active,
                                         PreviousAssignmentId previousAssignmentId) {
        return previousAssignmentId != null
                && active.getId().equals(previousAssignmentId.value());
    }

    private void validatePreviousAssignment(PreviousAssignmentId previousAssignmentId) {
        if (previousAssignmentId == null) return;
        if (findById(previousAssignmentId).isEmpty())
            throw new InvalidAssignmentStateException(
                    "Previous assignment [" + previousAssignmentId + "] does not belong to this Action.");
        if (replacementIndex.containsKey(previousAssignmentId))
            throw new DuplicateEntityException(
                    "Review assignment [" + previousAssignmentId + "] has already been replaced.");
    }

    private void indexReplacement(PreviousAssignmentId previousAssignmentId,
                                  ReviewAssignment assignment) {
        if (previousAssignmentId != null)
            replacementIndex.put(previousAssignmentId, assignment);
    }
}
