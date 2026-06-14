package org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.AssignTeamLeadCommand;
import org.dxc.changeservice.change.features.commands.assign_team_lead.application.port.in.IAssignTeamLeadHandler;
import org.springframework.http.ResponseEntity;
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
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;

@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
/**
 * Web adapter exposing the assign team lead use case.
 *
 * @author SAADEN Yassin
 */
public class AssignTeamLeadController {
    private final IAssignTeamLeadHandler assignTeamLeadHandler;

    public AssignTeamLeadController(IAssignTeamLeadHandler assignTeamLeadHandler) {
        this.assignTeamLeadHandler = assignTeamLeadHandler;
    }

    @Operation(
            summary = "Assign a team lead to review an action",
            operationId = "assignTeamLead"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Team lead assigned.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/{changeId}/actions/{actionId}/team-lead-assignment")
    public ResponseEntity<Void> assignTeamLead(@PathVariable UUID changeId,
                                               @PathVariable UUID actionId,
                                               @Valid @RequestBody AssignTeamLeadRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        assignTeamLeadHandler.handle(new AssignTeamLeadCommand(
                changeId,
                changeLeadId,
                actionId,
                request.teamLeadId()));
        return ResponseEntity.noContent().build();
    }
}
