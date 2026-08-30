package org.dxc.changeservice.change.features.queries.shared.application.projections;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;

import java.time.Instant;
import java.util.UUID;

/**
 * Flat read model for one Change. Child collection counts are computed in the
 * database so the detail response does not materialize the aggregate graph.
 */
public interface ChangeDetailProjection {
    UUID getId();

    String getChangeKey();

    String getTitle();

    String getDescription();

    String getClientCampusId();

    String getOwnerCampusId();

    ChangeStatus getStatus();

    Probability getProbability();

    ImpactLevel getImpactLevel();

    int getRiskScore();

    RiskLevel getRiskLevel();

    String getChangeLeadId();

    Instant getCreatedAt();

    long getActionCount();

    long getAttachmentCount();
}
