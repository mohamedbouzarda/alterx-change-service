package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;

import java.util.Objects;

/**
 * Value Object representing a replacement of a rejected review assignment by a new Team Lead.
 */
public final class TeamLeadReplacement {

    private final PreviousAssignmentId previousAssignmentId;
    private final TeamLeadId replacementTeamLeadId;

    private TeamLeadReplacement(PreviousAssignmentId previousAssignmentId, TeamLeadId replacementTeamLeadId) {
        this.previousAssignmentId = previousAssignmentId;
        this.replacementTeamLeadId = replacementTeamLeadId;
    }

    /**
     * Creates a validated Team Lead replacement value object.
     *
     * @param previousAssignmentId identifier of the rejected assignment being replaced
     * @param replacementTeamLeadId identifier of the replacement Team Lead
     * @return validated replacement
     */
    public static TeamLeadReplacement of(PreviousAssignmentId previousAssignmentId, TeamLeadId replacementTeamLeadId) {
        if (previousAssignmentId == null)
            throw new InvalidValueObjectException(DomainConstraints.PREVIOUS_ASSIGNMENT_ID_NOT_NULL_MESSAGE);
        if (replacementTeamLeadId == null)
            throw new InvalidValueObjectException(DomainConstraints.TEAM_LEAD_ID_NOT_NULL_MESSAGE);
        return new TeamLeadReplacement(previousAssignmentId, replacementTeamLeadId);
    }

    public PreviousAssignmentId previousAssignmentId() {
        return previousAssignmentId;
    }

    public TeamLeadId replacementTeamLeadId() {
        return replacementTeamLeadId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TeamLeadReplacement that)) return false;
        return Objects.equals(previousAssignmentId, that.previousAssignmentId)
                && Objects.equals(replacementTeamLeadId, that.replacementTeamLeadId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(previousAssignmentId, replacementTeamLeadId);
    }

    @Override
    public String toString() {
        return "TeamLeadReplacement{" +
                "previousAssignmentId=" + previousAssignmentId +
                ", replacementTeamLeadId=" + replacementTeamLeadId +
                '}';
    }
}
