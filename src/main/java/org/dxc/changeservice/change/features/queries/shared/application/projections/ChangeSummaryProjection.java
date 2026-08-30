package org.dxc.changeservice.change.features.queries.shared.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data JPA interface projection for paginated list queries.
 * The DB computes actionCount and attachmentCount via COUNT subqueries in a single SQL statement.
 * This eliminates the N+1 problem completely — no lazy collection loading occurs.
 *
 */
public interface ChangeSummaryProjection {
    /**
     * @return aggregate identifier
     */
    UUID getId();

    /**
     * @return business key
     */
    String getChangeKey();

    /**
     * @return change title
     */
    String getTitle();

    /**
     * @return client campus identifier
     */
    String getClientCampusId();

    /**
     * @return owner campus snapshot
     */
    String getOwnerCampusId();

    /**
     * @return lifecycle status
     */
    ChangeStatus getStatus();

    /**
     * @return derived risk level
     */
    RiskLevel getRiskLevel();

    /**
     * @return numeric risk score
     */
    int getRiskScore();

    /**
     * @return owning Change Lead identifier
     */
    String getChangeLeadId();

    /**
     * @return creation timestamp
     */
    Instant getCreatedAt();

    /**
     * @return number of actions computed by the query
     */
    long getActionCount();

    /**
     * @return number of attachments computed by the query
     */
    long getAttachmentCount();
}
