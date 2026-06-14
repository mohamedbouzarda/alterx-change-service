package org.dxc.changeservice.change.domain.events;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.seedwork.domain.events.AbstractDomainEvent;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain event raised when a new change is created.
 *
 * @author SAADEN Yassin
 */
public final class ChangeCreatedEvent extends AbstractDomainEvent {

    private final ChangeKey changeKey;
    private final Title title;
    private final ChangeLeadId changeLeadId;
    private final RiskLevel riskLevel;
    private final int riskScore;
    private final Probability probability;
    private final ImpactLevel impactLevel;

    /**
     * Creates a change-created event.
     *
     * @param changeId change aggregate identifier
     * @param changeKey change business key
     * @param title change title
     * @param changeLeadId Change Lead who created the change
     * @param riskLevel derived risk level
     * @param riskScore derived risk score
     * @param probability probability input
     * @param impactLevel impact input
     * @param occurredOn event occurrence timestamp
     */
    public ChangeCreatedEvent(UUID changeId,
                              ChangeKey changeKey,
                              Title title,
                              ChangeLeadId changeLeadId,
                              RiskLevel riskLevel,
                              int riskScore,
                              Probability probability,
                              ImpactLevel impactLevel,
                              Instant occurredOn) {
        super(changeId, occurredOn);
        this.changeKey = changeKey;
        this.title = title;
        this.changeLeadId = changeLeadId;
        this.riskLevel = riskLevel;
        this.riskScore = riskScore;
        this.probability = probability;
        this.impactLevel = impactLevel;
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
     * Returns the Change Lead who created the change.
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

    /**
     * Returns the probability input used to derive the risk assessment.
     *
     * @return probability
     */
    public Probability getProbability() {
        return probability;
    }

    /**
     * Returns the impact input used to derive the risk assessment.
     *
     * @return impact level
     */
    public ImpactLevel getImpactLevel() {
        return impactLevel;
    }
}
