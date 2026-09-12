package org.dxc.changeservice.change.features.commands.replace_team_leads.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.ReplaceTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.TeamLeadReplacementCommandItem;
import org.dxc.changeservice.change.features.commands.replace_team_leads.application.port.in.IReplaceTeamLeadsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Web adapter exposing the bulk replace team leads use case.
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes/{changeId}/actions/{actionId}/team-lead-replacement/bulk")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class ReplaceTeamLeadsController {

    private final IReplaceTeamLeadsHandler replaceTeamLeadsHandler;

    public ReplaceTeamLeadsController(IReplaceTeamLeadsHandler replaceTeamLeadsHandler) {
        this.replaceTeamLeadsHandler = replaceTeamLeadsHandler;
    }

    @Operation(
            summary = "Replace multiple rejected team lead assignments in bulk",
            operationId = "replaceTeamLeads"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Team lead assignments replaced.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<Void> replaceTeamLeads(@PathVariable UUID changeId,
                                                 @PathVariable UUID actionId,
                                                 @Valid @RequestBody ReplaceTeamLeadsRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        List<TeamLeadReplacementCommandItem> commandItems = request.replacements().stream()
                .map(item -> new TeamLeadReplacementCommandItem(item.previousAssignmentId(), item.replacementTeamLeadId()))
                .toList();
        replaceTeamLeadsHandler.handle(new ReplaceTeamLeadsCommand(
                changeId,
                changeLeadId,
                actionId,
                commandItems));
        return ResponseEntity.noContent().build();
    }
}
