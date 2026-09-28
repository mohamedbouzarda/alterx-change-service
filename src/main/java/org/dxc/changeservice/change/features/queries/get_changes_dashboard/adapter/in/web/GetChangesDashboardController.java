package org.dxc.changeservice.change.features.queries.get_changes_dashboard.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.GetChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.ChangesDashboardResponse;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.in.IGetChangesDashboardHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Web adapter exposing the Change Lead dashboard snapshot.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetChangesDashboardController {

    private final IGetChangesDashboardHandler handler;

    public GetChangesDashboardController(IGetChangesDashboardHandler handler) {
        this.handler = handler;
    }

    /**
     * Retrieves the dashboard snapshot scoped to the authenticated Change Lead.
     *
     * @param jwt authenticated user's JWT token
     * @return dashboard metrics and recent changes
     */
    @Operation(
            summary = "Get changes dashboard snapshot for Change Lead",
            operationId = "getChangesDashboard"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Dashboard snapshot retrieved.", content = @Content(schema = @Schema(implementation = ChangesDashboardResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication is required.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to view the Change Lead dashboard.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/dashboard")
    public ResponseEntity<ChangesDashboardResponse> getDashboard(
            @AuthenticationPrincipal Jwt jwt
    ) {
        String changeLeadId = jwt.getSubject();
        return ResponseEntity.ok(handler.handle(new GetChangesDashboardQuery(changeLeadId)));
    }
}
