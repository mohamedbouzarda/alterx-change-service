package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised after an Outsourcing Manager decision is applied to a change.
 *
 * @author SAADEN Yassin
 */
public class OutsourcingManagerDecisionRecordedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title changeTitle;
    private final ChangeClientCampusId changeClientCampusId;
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
     * @param occurredOn event occurrence timestamp
     */
    public OutsourcingManagerDecisionRecordedEvent(UUID changeId, ChangeKey changeKey,
                                                   Title changeTitle,
                                                   ChangeClientCampusId changeClientCampusId,
                                                   ChangeLeadId changeLeadId,
                                                   ReviewDecision decision,
                                                   String justification,
                                                   Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.changeTitle = changeTitle;
        this.changeClientCampusId = changeClientCampusId;
        this.changeLeadId = changeLeadId;
        this.decision = decision;
        this.justification = justification;
    }

    public Title getChangeTitle() { return changeTitle; }

    public ChangeClientCampusId getChangeClientCampusId() { return changeClientCampusId; }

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
