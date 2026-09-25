package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.shared.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a Team Lead records a review decision on an Action.
 * <p>
 * The event carries enough business context for downstream notification
 * consumers to inform the Change Lead without reading the Change aggregate.
 *
 */
public class TeamLeadDecisionRecordedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;
    private final ChangeLeadId changeLeadId;
    private final UUID actionId;
    private final ActionKey actionKey;
    private final Title actionTitle;
    private final UUID assignmentId;
    private final ActionStatus resultingActionStatus;
    private final TeamLeadId teamLeadId;
    private final ReviewDecision decision;
    private final String justification;

    /**
     * Creates a team-lead-decision-recorded event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param changeTitle change title shown in notifications
     * @param changeLeadId Change Lead identifier to notify
     * @param actionId reviewed action identifier
     * @param actionKey reviewed action business key
     * @param actionTitle reviewed action title
     * @param teamLeadId Team Lead who recorded the decision
     * @param decision recorded review decision
     * @param justification decision justification
     * @param clientCampusId client campus identifier
     * @param ownerCampusId owner campus identifier
     * @param assignmentId assignment identifier
     * @param resultingActionStatus action status resulting from the decision
     * @param occurredOn event occurrence timestamp
     */
    public TeamLeadDecisionRecordedEvent(UUID changeId,
                                         ChangeKey changeKey,
                                         Title changeTitle,
                                         CampusId clientCampusId,
                                         CampusId ownerCampusId,
                                         ChangeLeadId changeLeadId,
                                         UUID actionId,
                                         ActionKey actionKey,
                                         Title actionTitle,
                                         UUID assignmentId,
                                         ActionStatus resultingActionStatus,
                                         TeamLeadId teamLeadId,
                                         ReviewDecision decision,
                                         String justification,
                                         Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.changeLeadId = changeLeadId;
        this.actionId = actionId;
        this.actionKey = actionKey;
        this.actionTitle = actionTitle;
        this.assignmentId = assignmentId;
        this.resultingActionStatus = resultingActionStatus;
        this.teamLeadId = teamLeadId;
        this.decision = decision;
        this.justification = justification;
    }

    public TeamLeadDecisionRecordedEvent(UUID changeId,
                                         ChangeKey changeKey,
                                         Title changeTitle,
                                         CampusId clientCampusId,
                                         CampusId ownerCampusId,
                                         ChangeLeadId changeLeadId,
                                         UUID actionId,
                                         Title actionTitle,
                                         UUID assignmentId,
                                         ActionStatus resultingActionStatus,
                                         TeamLeadId teamLeadId,
                                         ReviewDecision decision,
                                         String justification,
                                         Instant occurredOn) {
        this(changeId, changeKey, changeTitle, clientCampusId, ownerCampusId, changeLeadId,
                actionId, null, actionTitle, assignmentId, resultingActionStatus,
                teamLeadId, decision, justification, occurredOn);
    }

    public CampusId getClientCampusId() {
        return clientCampusId;
    }

    public CampusId getOwnerCampusId() {
        return ownerCampusId;
    }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getChangeKey() {
        return changeKey;
    }

    /**
     * Returns the change title.
     *
     * @return change title
     */
    public Title getChangeTitle() {
        return changeTitle;
    }

    /**
     * Returns the Change Lead identifier.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getChangeLeadId() {
        return changeLeadId;
    }

    /**
     * Returns the reviewed action identifier.
     *
     * @return action identifier
     */
    public UUID getActionId() {
        return actionId;
    }

    public ActionKey getActionKey() {
        return actionKey;
    }

    /**
     * Returns the reviewed action title.
     *
     * @return action title
     */
    public Title getActionTitle() {
        return actionTitle;
    }

    public UUID getAssignmentId() {
        return assignmentId;
    }

    public ActionStatus getResultingActionStatus() {
        return resultingActionStatus;
    }

    /**
     * Returns the Team Lead who recorded the decision.
     *
     * @return Team Lead identifier
     */
    public TeamLeadId getTeamLeadId() {
        return teamLeadId;
    }

    /**
     * Returns the recorded review decision.
     *
     * @return review decision
     */
    public ReviewDecision getDecision() {
        return decision;
    }

    /**
     * Returns the decision justification.
     *
     * @return justification text
     */
    public String getJustification() {
        return justification;
    }
}
