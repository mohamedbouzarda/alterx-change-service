package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the filter review assignments request use case.
 *
 * @author SAADEN Yassin
 */
public record FilterReviewAssignmentsRequest(
        String teamLeadId,
        Boolean isPending,
        String decision,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant assignedAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant assignedBefore,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant reviewedAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant reviewedBefore,
        int page,
        int size,
        List<String> sort
) {
    public FilterReviewAssignmentsRequest {
        if (size == 0) size = 20;
    }
}
