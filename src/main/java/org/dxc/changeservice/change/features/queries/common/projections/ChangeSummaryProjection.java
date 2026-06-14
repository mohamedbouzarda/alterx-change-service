package org.dxc.changeservice.change.features.queries.common.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;
import java.util.UUID;

/**
 * Spring Data JPA interface projection for paginated list queries.
 * The DB computes actionCount and attachmentCount via COUNT subqueries in a single SQL statement.
 * This eliminates the N+1 problem completely — no lazy collection loading occurs.
 *
 * @author SAADEN Yassin
 */
public interface ChangeSummaryProjection {
    UUID getId();

    String getChangeKey();

    String getTitle();

    ChangeStatus getStatus();

    RiskLevel getRiskLevel();

    int getRiskScore();

    String getChangeLeadId();

    Instant getCreatedAt();

    Instant getSubmittedAt();

    long getActionCount();      // computed: COUNT(actions)

    long getAttachmentCount();  // computed: COUNT(attachments)
}
