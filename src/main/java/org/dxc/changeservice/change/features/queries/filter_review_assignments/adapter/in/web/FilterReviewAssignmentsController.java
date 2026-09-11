package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.FilterReviewAssignmentsQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in.IFilterReviewAssignmentsHandler;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.shared.adapter.in.web.utils.WebPaginationMapper;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the filter review assignments use case.
 *
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RestController
@RequestMapping("/changes/{changeId}/actions/{actionId}/review-assignments")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class FilterReviewAssignmentsController {
    private final IFilterReviewAssignmentsHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public FilterReviewAssignmentsController(
            IFilterReviewAssignmentsHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }
    @Operation(
            summary = "List review assignments for an action",
            operationId = "listActionReviewAssignments"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review assignments retrieved for the action.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<ReviewAssignmentSummaryResponse>> listByAction(
            @PathVariable UUID changeId,
            @PathVariable UUID actionId,
            @Valid @ParameterObject @ModelAttribute FilterReviewAssignmentsRequest request,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .teamLeadId(request.teamLeadId())
                .isPending(request.isPending())
                .decision(request.decision() != null ? ReviewDecision.valueOf(request.decision().toUpperCase()) : null)
                .assignedAfter(request.assignedAfter())
                .assignedBefore(request.assignedBefore())
                .reviewedAfter(request.reviewedAfter())
                .reviewedBefore(request.reviewedBefore())
                .build();
        return ResponseEntity.ok(
                handler.handle(new FilterReviewAssignmentsQuery(
                        changeId,
                        actionId,
                        filter,
                        WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort())
                )));
    }
}
