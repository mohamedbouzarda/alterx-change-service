package org.dxc.changeservice.change.features.queries.filter_deleted_changes.adapter.in.web;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/** HTTP query parameters for the soft-deleted Change list. */
public record DeletedChangeFilterRequest(
        String status,
        String riskLevel,
        Integer riskScoreMin,
        Integer riskScoreMax,
        String probability,
        String impactLevel,
        @Size(max = DomainConstraints.CAMPUS_ID_MAX_LENGTH, message = DomainConstraints.CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE)
        String clientCampusId,
        @Size(max = DomainConstraints.CAMPUS_ID_MAX_LENGTH, message = DomainConstraints.CAMPUS_ID_MAX_LENGTH_EXCEEDED_MESSAGE)
        String ownerCampusId,
        @Size(max = DomainConstraints.CHANGE_KEY_MAX_LENGTH, message = DomainConstraints.CHANGE_KEY_MAX_LENGTH_EXCEEDED_MESSAGE)
        String keyContains,
        @Size(max = DomainConstraints.TITLE_MAX_LENGTH, message = DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE)
        String titleContains,
        @Size(max = DomainConstraints.DESCRIPTION_MAX_LENGTH, message = DomainConstraints.DESCRIPTION_MAX_LENGTH_EXCEEDED_MESSAGE)
        String descriptionContains,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant createdBefore,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant deletedAfter,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant deletedBefore,
        @Min(value = 0, message = "Page number must be greater than or equal to 0.") Integer page,
        @Min(value = 1, message = "Page size must be greater than or equal to 1.")
        @Max(value = 100, message = "Page size must be less than or equal to 100.") Integer size,
        List<String> sort
) {
    public DeletedChangeFilterRequest {
        page = page == null ? 0 : page;
        size = size == null ? 20 : size;
    }
}
