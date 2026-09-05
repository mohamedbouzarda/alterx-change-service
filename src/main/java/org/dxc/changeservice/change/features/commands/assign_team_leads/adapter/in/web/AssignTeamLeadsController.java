package org.dxc.changeservice.change.features.commands.assign_team_leads.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.assign_team_leads.application.AssignTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.assign_team_leads.application.port.in.IAssignTeamLeadsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Web adapter exposing the bulk assign team leads use case.
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class AssignTeamLeadsController {
    private final IAssignTeamLeadsHandler assignTeamLeadsHandler;

    public AssignTeamLeadsController(IAssignTeamLeadsHandler assignTeamLeadsHandler) {
        this.assignTeamLeadsHandler = assignTeamLeadsHandler;
    }

    @Operation(
            summary = "Assign multiple team leads to review an action in bulk",
            operationId = "assignTeamLeads"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Team leads assigned.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{changeId}/actions/{actionId}/team-lead-assignments/bulk")
    public ResponseEntity<Void> assignTeamLeads(@PathVariable UUID changeId,
                                                @PathVariable UUID actionId,
                                                @Valid @RequestBody AssignTeamLeadsRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        assignTeamLeadsHandler.handle(new AssignTeamLeadsCommand(
                changeId,
                changeLeadId,
                actionId,
                request.teamLeadIds()));
        return ResponseEntity.noContent().build();
    }
}
