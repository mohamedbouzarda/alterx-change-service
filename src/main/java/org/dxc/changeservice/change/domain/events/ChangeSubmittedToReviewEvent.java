package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Fired when the Change is submitted to the Supplier Manager.
 *
 * @author SAADEN Yassin
 */
public final class ChangeSubmittedToReviewEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;         // added — Approval Service needs the title for its review case
    private final ChangeLeadId changeLeadId;  // added
    private final RiskLevel riskLevel;     // added — Approval Service decides priority by risk
    private final int riskScore;        // added

    /**
     * Creates a change-submitted-to-review event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param title change title
     * @param changeLeadId Change Lead responsible for the change
     * @param riskLevel derived risk level
     * @param riskScore derived risk score
     * @param occurredOn event occurrence timestamp
     */
    public ChangeSubmittedToReviewEvent(UUID changeId,
                                        ChangeKey changeKey,
                                        Title title,
                                        ChangeLeadId changeLeadId,
                                        RiskLevel riskLevel,
                                        int riskScore,
                                        Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
        this.changeLeadId = changeLeadId;
        this.riskLevel = riskLevel;
        this.riskScore = riskScore;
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
     * @return title
     */
    public Title getTitle() {
        return title;
    }

    /**
     * Returns the Change Lead responsible for the change.
     *
     * @return Change Lead identifier
     */
    public ChangeLeadId getChangeLeadId() {
        return changeLeadId;
    }

    /**
     * Returns the derived risk level.
     *
     * @return risk level
     */
    public RiskLevel getRiskLevel() {
        return riskLevel;
    }

    /**
     * Returns the derived risk score.
     *
     * @return risk score
     */
    public int getRiskScore() {
        return riskScore;
    }

}
