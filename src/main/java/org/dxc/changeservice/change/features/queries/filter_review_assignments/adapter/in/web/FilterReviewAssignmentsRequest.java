package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the filter review assignments request use case.
 *
 * @param teamLeadId Team Lead identifier
 * @param isPending whether the assignment is still pending
 * @param decision recorded review decision
 * @param assignedAfter inclusive lower assignment timestamp filter
 * @param assignedBefore inclusive upper assignment timestamp filter
 * @param reviewedAfter inclusive lower review timestamp filter
 * @param reviewedBefore inclusive upper review timestamp filter
 * @param page page value
 * @param size size value
 * @param sort applied sort metadata
 * @author SAADEN Yassin
 *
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
    /**
     * Validates and normalizes the record components.
     */
    public FilterReviewAssignmentsRequest {
        if (size == 0) size = 20;
    }
}
