package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the filter action request use case.
 *
 * @param status lifecycle status
 * @param keyContains case-insensitive action business key search term
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param hasPendingAssignment whether a pending assignment must exist
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 * @param page zero-based page number
 * @param size requested page size limit
 * @param sort applied sort metadata
 *
 */
public record FilterActionRequest(
        String status,
        @Size(max = DomainConstraints.ACTION_KEY_MAX_LENGTH,
                message = DomainConstraints.ACTION_KEY_MAX_LENGTH_EXCEEDED_MESSAGE)
        String keyContains,
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String titleContains,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String descriptionContains,
        Boolean hasPendingAssignment,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore,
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
    public FilterActionRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
