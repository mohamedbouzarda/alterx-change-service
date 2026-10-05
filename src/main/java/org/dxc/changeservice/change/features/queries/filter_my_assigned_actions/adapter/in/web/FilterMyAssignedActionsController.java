package org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.FilterMyAssignedActionsQuery;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.dtos.MyAssignedActionResponse;
import org.dxc.changeservice.change.features.queries.filter_my_assigned_actions.application.port.in.IFilterMyAssignedActionsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Web adapter exposing the Actions the calling Team Lead is responsible for executing.
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes/my-assigned-actions")
@RolesAllowed("TEAM_LEAD")
@RestController
@Validated
public class FilterMyAssignedActionsController {
    private final IFilterMyAssignedActionsHandler handler;

    public FilterMyAssignedActionsController(IFilterMyAssignedActionsHandler handler) {
        this.handler = handler;
    }

    /**
     * Lists the Actions the caller approved and must execute (ready for execution, in progress, or done).
     * The Team Lead is always the token subject; no identifier is accepted from the client.
     *
     * @param request pagination parameters
     * @param jwt authenticated Team Lead JWT
     * @return one page of assigned Actions, Actions in progress first
     */
    @Operation(
            summary = "List the Actions assigned to the authenticated team lead for execution",
            operationId = "listMyAssignedActions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assigned Actions retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not a team lead.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<MyAssignedActionResponse>> listAssigned(
            @Valid @ParameterObject @ModelAttribute FilterMyAssignedActionsRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(handler.handle(new FilterMyAssignedActionsQuery(
                jwt.getSubject(),
                PageQuery.of(request.page(), request.size()))));
    }
}
