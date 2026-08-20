package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.features.queries.common.dtos.*;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeDetailProjection;

/**
 * Pure static utility — no framework, no MapStruct needed for projections.
 *
 */
public final class ChangeProjectionToDto {

    private ChangeProjectionToDto() {
    }

    // -------------------------------------------------------------------------
    // From projection (list endpoints — avoids loading full object graph)
    // -------------------------------------------------------------------------
    /**
     * Maps the projection to a summary response.
     *
     * @param projection query projection
     * @return mapped target representation
     */
    public static ChangeSummaryResponse toSummaryResponse(ChangeSummaryProjection projection) {
        return new ChangeSummaryResponse(
                projection.getId(),
                projection.getChangeKey(),
                projection.getTitle(),
                projection.getClientCampusId(),
                projection.getOwnerCampusId(),
                projection.getStatus().name(),
                projection.getRiskLevel().name(),
                projection.getRiskScore(),
                projection.getChangeLeadId(),
                projection.getCreatedAt(),
                projection.getActionCount(),
                projection.getAttachmentCount()
        );
    }

    /**
     * Maps the flat one-Change read model to the detail response.
     *
     * @param projection database read model
     * @return detail response without nested collections
     */
    public static ChangeDetailResponse toDetailResponse(ChangeDetailProjection projection) {
        return new ChangeDetailResponse(
                projection.getId(),
                projection.getChangeKey(),
                projection.getTitle(),
                projection.getDescription(),
                projection.getClientCampusId(),
                projection.getOwnerCampusId(),
                projection.getStatus().name(),
                projection.getProbability().name(),
                projection.getImpactLevel().name(),
                projection.getRiskScore(),
                projection.getRiskLevel().name(),
                projection.getChangeLeadId(),
                projection.getCreatedAt(),
                projection.getActionCount(),
                projection.getAttachmentCount()
        );
    }





}
