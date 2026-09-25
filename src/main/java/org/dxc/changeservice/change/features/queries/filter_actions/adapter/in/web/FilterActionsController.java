package org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.features.queries.filter_actions.application.ActionFilter;
import org.dxc.changeservice.change.features.queries.filter_actions.application.FilterActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_actions.application.port.in.IFilterActionsHandler;
import org.dxc.changeservice.change.features.queries.filter_actions.application.dtos.ActionSummaryResponse;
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
 * Web adapter exposing the filter actions use case.
 *
 */
@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RestController
@RequestMapping("/changes/{changeId}/actions")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class FilterActionsController {
    private final IFilterActionsHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public FilterActionsController(
            IFilterActionsHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }
    @Operation(
            summary = "List actions for a change",
            operationId = "listChangeActions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Actions retrieved for the change.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<ActionSummaryResponse>> listByChange(
            @PathVariable UUID changeId,
            @Valid @ParameterObject @ModelAttribute FilterActionRequest request,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        ActionFilter filter = ActionFilter.builder()
                .status(request.status() != null ? ActionStatus.valueOf(request.status().toUpperCase()) : null)
                .keyContains(request.keyContains())
                .titleContains(request.titleContains())
                .descriptionContains(request.descriptionContains())
                .hasPendingAssignment(request.hasPendingAssignment())
                .createdAfter(request.createdAfter())
                .createdBefore(request.createdBefore())
                .build();
        return ResponseEntity.ok(
                handler.handle(new FilterActionsQuery(
                        changeId,
                        filter,
                        WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort())
                )));
    }
}
