package org.dxc.changeservice.change.features.queries.get_action_by_id.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.dtos.ActionDetailResponse;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.GetActionByIdQuery;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.in.IGetActionByIdHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Web adapter exposing a bounded Action detail read.
 */
@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RestController
@RequestMapping("/changes/{changeId}/actions")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetActionByIdController {

    private final IGetActionByIdHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetActionByIdController(IGetActionByIdHandler handler, ChangeReadAccessAuthorizer accessAuthorizer) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }

    @Operation(summary = "Get an action by ID", operationId = "getChangeActionById")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Action retrieved.", content = @Content(schema = @Schema(implementation = ActionDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced Action was not found in the Change.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{actionId}")
    public ResponseEntity<ActionDetailResponse> getById(
            @PathVariable UUID changeId,
            @PathVariable UUID actionId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        return ResponseEntity.ok(handler.handle(new GetActionByIdQuery(changeId, actionId)));
    }
}
