package org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.ReviewAssignmentFilter;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.FilterReviewAssignmentsQuery;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.port.in.IFilterReviewAssignmentsHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ReviewAssignmentSummaryResponse;
import org.dxc.changeservice.seedwork.adapter.in.web.utils.WebPaginationMapper;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the filter review assignments use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RestController
@RolesAllowed("CHANGE_LEAD")
@Validated
public class FilterReviewAssignmentsController {
    private final IFilterReviewAssignmentsHandler handler;
    /**
     * Initializes FilterReviewAssignmentsController with its required collaborators.
     *
     * @param handler handler
     */

    public FilterReviewAssignmentsController(IFilterReviewAssignmentsHandler handler) {
        this.handler = handler;
    }
    @Operation(
            summary = "Filter review assignments globally",
            operationId = "filterReviewAssignments"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review assignments retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Filters resources across the global read model.
     *
     * @param request request payload
     * @return HTTP response
     */
    @GetMapping("/review-assignments/filter")
    public ResponseEntity<PageResponse<ReviewAssignmentSummaryResponse>> filterGlobal(
            @Valid @ParameterObject @ModelAttribute FilterReviewAssignmentsRequest request) {
        return filter(
                null,
                null,
                request
        );
    }

    @Operation(
            summary = "Filter review assignments for a change",
            operationId = "filterReviewAssignmentsByChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review assignments retrieved for the change.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Filters resources that belong to a change.
     *
     * @param changeId change aggregate identifier
     * @param request request payload
     * @return HTTP response
     */
    @GetMapping("/changes/{changeId}/review-assignments/filter")
    public ResponseEntity<PageResponse<ReviewAssignmentSummaryResponse>> filterByChange(
            @PathVariable UUID changeId,
            @Valid @ParameterObject @ModelAttribute FilterReviewAssignmentsRequest request) {
        return filter(
                null,
                changeId,
                request
        );
    }

    @Operation(
            summary = "Filter review assignments for an action",
            operationId = "filterReviewAssignmentsByAction"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Review assignments retrieved for the action.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Filters resources that belong to an action.
     *
     * @param actionId action identifier
     * @param request request payload
     * @return HTTP response
     */
    @GetMapping("/actions/{actionId}/review-assignments/filter")
    public ResponseEntity<PageResponse<ReviewAssignmentSummaryResponse>> filterByAction(
            @PathVariable UUID actionId,
            @Valid @ParameterObject @ModelAttribute FilterReviewAssignmentsRequest request) {
        return filter(
                actionId,
                null,
                request
        );
    }

    private ResponseEntity<PageResponse<ReviewAssignmentSummaryResponse>> filter(
            UUID actionId,
            UUID changeId,
            FilterReviewAssignmentsRequest request
    ) {
        ReviewAssignmentFilter filter = ReviewAssignmentFilter.builder()
                .actionId(actionId)
                .changeId(changeId)
                .teamLeadId(request.teamLeadId())
                .isPending(request.isPending())
                .decision(request.decision() != null ? ReviewDecision.valueOf(request.decision().toUpperCase()) : null)
                .assignedAfter(request.assignedAfter())
                .assignedBefore(request.assignedBefore())
                .reviewedAfter(request.reviewedAfter())
                .reviewedBefore(request.reviewedBefore())
                .build();
        return ResponseEntity.ok(
                handler.handle(new FilterReviewAssignmentsQuery(filter, WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort()))));
    }
}