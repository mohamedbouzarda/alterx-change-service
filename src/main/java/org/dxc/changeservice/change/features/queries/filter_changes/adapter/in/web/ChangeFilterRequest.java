package org.dxc.changeservice.change.features.queries.filter_changes.adapter.in.web;

import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
 * @param clientCampusId client campus identifier
 * @param ownerCampusId owner campus identifier
 * @param keyContains case-insensitive change business key search term
 * @param titleContains case-insensitive title search term
 * @param descriptionContains case-insensitive description search term
 * @param createdAfter inclusive lower creation timestamp filter
 * @param createdBefore inclusive upper creation timestamp filter
 * @param page zero-based page number
 * @param size requested page size limit
 * @param sort applied sort metadata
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
        @Size(max = DomainConstraints.CAMPUS_ID_MAX_LENGTH,
                message = DomainConstraints.CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE)
        String clientCampusId,
        @Size(max = DomainConstraints.CAMPUS_ID_MAX_LENGTH,
                message = DomainConstraints.CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE)
        String ownerCampusId,
        @Size(max = DomainConstraints.CHANGE_KEY_MAX_LENGTH,
                message = DomainConstraints.CHANGE_KEY_MAX_LENGTH_EXCEEDED_MESSAGE)
        String keyContains,
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String titleContains,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String descriptionContains,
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
    public ChangeFilterRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
