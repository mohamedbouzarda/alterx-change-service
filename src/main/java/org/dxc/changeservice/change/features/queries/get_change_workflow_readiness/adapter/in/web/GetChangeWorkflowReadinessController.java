package org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.GetChangeWorkflowReadinessQuery;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.dtos.ChangeWorkflowReadinessResponse;
import org.dxc.changeservice.change.features.queries.get_change_workflow_readiness.application.port.in.IGetChangeWorkflowReadinessHandler;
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
 * Web adapter exposing the read-only workflow readiness projection of a Change.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetChangeWorkflowReadinessController {

    private final IGetChangeWorkflowReadinessHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetChangeWorkflowReadinessController(
            IGetChangeWorkflowReadinessHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }

    /**
     * Retrieves the workflow readiness facts for a Change.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user's JWT token
     * @param authentication current authentication context
     * @return workflow readiness response
     */
    @Operation(
            summary = "Get change workflow readiness projection",
            operationId = "getChangeWorkflowReadiness"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Workflow readiness retrieved.", content = @Content(schema = @Schema(implementation = ChangeWorkflowReadinessResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{changeId}/workflow-readiness")
    public ResponseEntity<ChangeWorkflowReadinessResponse> getWorkflowReadiness(
            @PathVariable UUID changeId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        return ResponseEntity.ok(handler.handle(new GetChangeWorkflowReadinessQuery(changeId)));
    }
}
