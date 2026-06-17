package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.change.features.queries.filter_actions.application.FilterActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.in.IFilterActionsHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ActionSummaryResponse;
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
 * Web adapter exposing the filter actions use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RestController
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD"})
@Validated
public class FilterActionsController {
    private final IFilterActionsHandler handler;
    /**
     * Initializes FilterActionsController with its required collaborators.
     *
     * @param handler handler
     */

    public FilterActionsController(IFilterActionsHandler handler) {
        this.handler = handler;
    }
    @Operation(
            summary = "Filter actions globally",
            operationId = "filterActions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actions retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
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
    @GetMapping("/actions/filter")
    public ResponseEntity<PageResponse<ActionSummaryResponse>> filterGlobal(
            @Valid @ParameterObject @ModelAttribute FilterActionRequest request) {
        return filter(
                null,
                request
        );
    }

    @Operation(
            summary = "Filter actions for a change",
            operationId = "filterActionsByChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actions retrieved for the change.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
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
    @GetMapping("/changes/{changeId}/actions/filter")
    public ResponseEntity<PageResponse<ActionSummaryResponse>> filterByChange(
            @PathVariable UUID changeId,
            @Valid @ParameterObject @ModelAttribute FilterActionRequest request
    ) {
        return filter(
                changeId,
                request
        );
    }

    private ResponseEntity<PageResponse<ActionSummaryResponse>> filter(
            UUID changeId,
            FilterActionRequest request
    ) {
        ActionFilter filter = ActionFilter.builder()
                .changeId(changeId)
                .status(request.status() != null ? ActionStatus.valueOf(request.status().toUpperCase()) : null)
                .titleContains(request.titleContains())
                .descriptionContains(request.descriptionContains())
                .hasPendingAssignment(request.hasPendingAssignment())
                .createdAfter(request.createdAfter())
                .createdBefore(request.createdBefore())
                .build();
        return ResponseEntity.ok(
                handler.handle(new FilterActionsQuery(filter, WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort()))));
    }
}
