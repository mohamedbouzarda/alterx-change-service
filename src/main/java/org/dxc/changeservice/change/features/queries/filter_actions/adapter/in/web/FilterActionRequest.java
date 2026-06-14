package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import jakarta.validation.constraints.Size;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.Instant;
import java.util.List;

/**
 * Inbound adapter that triggers the filter action request use case.
 *
 * @author SAADEN Yassin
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
    public FilterActionRequest {
        if (size == 0) size = 20;
    }
}
