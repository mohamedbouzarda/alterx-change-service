package org.dxc.changeservice.change.features.commands.replace_team_lead.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.replace_team_lead.application.ReplaceTeamLeadCommand;
import org.dxc.changeservice.change.features.commands.replace_team_lead.application.port.in.IReplaceTeamLeadHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Web adapter exposing the replace team lead use case.
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes/{changeId}/actions/{actionId}/team-lead-replacement")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class ReplaceTeamLeadController {

    private final IReplaceTeamLeadHandler replaceTeamLeadHandler;

    public ReplaceTeamLeadController(IReplaceTeamLeadHandler replaceTeamLeadHandler) {
        this.replaceTeamLeadHandler = replaceTeamLeadHandler;
    }

    @Operation(
            summary = "Replace a rejected team lead assignment",
            operationId = "replaceTeamLead"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Team lead assignment replaced.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Void> replaceTeamLead(@PathVariable UUID changeId,
                                                @PathVariable UUID actionId,
                                                @Valid @RequestBody ReplaceTeamLeadRequest request,
                                                @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        replaceTeamLeadHandler.handle(new ReplaceTeamLeadCommand(
                changeId,
                changeLeadId,
                actionId,
                request.previousAssignmentId(),
                request.replacementTeamLeadId()));
        return ResponseEntity.noContent().build();
    }
}
