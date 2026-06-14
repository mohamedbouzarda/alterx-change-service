package org.dxc.changeservice.change.features.queries.filter_changes.adapter.in.web;

import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the change filter request use case.
 *
 * @param status lifecycle status
 * @param riskLevel derived risk level
 * @param riskScoreMin minimum risk score filter
 * @param riskScoreMax maximum risk score filter
 * @param probability risk probability input
 * @param impactLevel risk impact input
 * @param changeLeadId Change Lead identifier
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param submittedAfter inclusive lower supplier submission timestamp filter
 * @param submittedBefore inclusive upper supplier submission timestamp filter
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 * @param page page value
 * @param size size value
 * @param sort applied sort metadata
 * @author SAADEN Yassin
 *
 */
public record ChangeFilterRequest(
        String status,
        String riskLevel,
        Integer riskScoreMin,
        Integer riskScoreMax,
        String probability,
        String impactLevel,
        String changeLeadId,
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String titleContains,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String descriptionContains,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant submittedAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant submittedBefore,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore,
        int page,
        int size,
        List<String> sort
) {
    // Default values if not provided in URL
    /**
     * Validates and normalizes the record components.
     */
    public ChangeFilterRequest {
        if (size == 0) size = 20;
    }
}
