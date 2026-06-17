package org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.NotifyAssignedTeamLeadsCommand;
import org.dxc.changeservice.change.features.commands.notify_assigned_team_leads.application.port.in.INotifyAssignedTeamLeadsHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the notify assigned team leads use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class NotifyAssignedTeamLeadsController {
    private final INotifyAssignedTeamLeadsHandler notifyAssignedTeamLeadsHandler;
    /**
     * Initializes NotifyAssignedTeamLeadsController with its required collaborators.
     *
     * @param notifyAssignedTeamLeadsHandler notify assigned team leads handler
     */

    public NotifyAssignedTeamLeadsController(INotifyAssignedTeamLeadsHandler notifyAssignedTeamLeadsHandler) {
        this.notifyAssignedTeamLeadsHandler = notifyAssignedTeamLeadsHandler;
    }
    /**
     * Handles the notify assigned team leads request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Notify assigned team leads for a change",
            operationId = "notifyAssignedTeamLeads"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Assigned team leads notified.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the notify assigned team leads operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/notifyAssignedTeamLeads")
    public ResponseEntity<Void> notifyAssignedTeamLeads(@PathVariable UUID changeId,
                                                        @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        notifyAssignedTeamLeadsHandler.handle(new NotifyAssignedTeamLeadsCommand(changeId, changeLeadId));
        return ResponseEntity.noContent().build();
    }
}
