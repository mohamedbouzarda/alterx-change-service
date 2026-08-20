package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.*;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised after an Outsourcing Manager decision is applied to a change.
 *
 */
public class OutsourcingManagerDecisionRecordedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final CampusId clientCampusId;
    private final CampusId ownerCampusId;
    private final ChangeLeadId changeLeadId;
    private final ReviewDecision decision;
    private final String justification;

    /**
     * Creates an outsourcing-manager-decision event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param decision recorded decision
     * @param justification decision justification
     * @param changeTitle change title
     * @param clientCampusId client campus identifier
     * @param ownerCampusId owner campus identifier
     * @param changeLeadId Change Lead identifier
     * @param occurredOn event occurrence timestamp
     */
    public OutsourcingManagerDecisionRecordedEvent(UUID changeId, ChangeKey changeKey,
                                                   Title changeTitle,
                                                   CampusId clientCampusId,
                                                   CampusId ownerCampusId,
                                                   ChangeLeadId changeLeadId,
                                                   ReviewDecision decision,
                                                   String justification,
                                                   Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.clientCampusId = clientCampusId;
        this.ownerCampusId = ownerCampusId;
        this.changeLeadId = changeLeadId;
        this.decision = decision;
        this.justification = justification;
    }

    public Title getChangeTitle() { return changeTitle; }

    public CampusId getClientCampusId() { return clientCampusId; }

    public CampusId getOwnerCampusId() { return ownerCampusId; }

    public ChangeLeadId getChangeLeadId() { return changeLeadId; }

    /**
     * Returns the change business key.
     *
     * @return change key
     */
    public ChangeKey getChangeKey() {
        return changeKey;
    }

    /**
     * Returns the recorded Outsourcing Manager decision.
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
