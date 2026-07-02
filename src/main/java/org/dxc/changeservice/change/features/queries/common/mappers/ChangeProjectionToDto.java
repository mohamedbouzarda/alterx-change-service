package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.features.queries.common.dtos.*;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;

/**
 * Pure static utility — no framework, no MapStruct needed for projections.
 *
 * @author SAADEN Yassin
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
     * @return the converted
     */
    public static ChangeSummaryResponse toSummaryResponse(ChangeSummaryProjection projection) {
        return new ChangeSummaryResponse(
                projection.getId(),
                projection.getChangeKey(),
                projection.getTitle(),
                projection.getChangeClientCampusId(),
                projection.getStatus().name(),
                projection.getRiskLevel().name(),
                projection.getRiskScore(),
                projection.getChangeLeadId(),
                projection.getCreatedAt(),
                projection.getActionCount(),
                projection.getAttachmentCount()
        );
    }





}
