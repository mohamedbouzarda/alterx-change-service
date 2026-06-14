package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the filter action request use case.
 *
 * @param status lifecycle status
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param hasPendingAssignment whether a pending assignment must exist
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 * @param page page value
 * @param size size value
 * @param sort applied sort metadata
 * @author SAADEN Yassin
 *
 */
public record FilterActionRequest(
        String status,
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String titleContains,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String descriptionContains,
        Boolean hasPendingAssignment,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore,
        int page,
        int size,
        List<String> sort
) {
    /**
     * Validates and normalizes the record components.
     */
    public FilterActionRequest {
        if (size == 0) size = 20;
    }
}
