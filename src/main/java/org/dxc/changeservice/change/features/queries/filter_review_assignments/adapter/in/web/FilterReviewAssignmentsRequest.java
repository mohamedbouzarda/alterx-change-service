package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
 * @param page zero-based page number
 * @param size requested page size limit
 * @param sort applied sort metadata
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
        @Min(value = 0, message = "Page number must be greater than or equal to 0.")
        Integer page,
        @Min(value = 1, message = "Page size must be greater than or equal to 1.")
        @Max(value = 100, message = "Page size must be less than or equal to 100.")
        Integer size,
        List<String> sort
) {
    /**
     * Validates and normalizes the record components.
     */
    public FilterReviewAssignmentsRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
