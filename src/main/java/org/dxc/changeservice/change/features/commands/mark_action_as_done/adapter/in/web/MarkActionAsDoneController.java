package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.MarkActionAsDoneCommand;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.application.port.in.IMarkActionAsDoneHandler;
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
/**
 * Web adapter exposing the mark action as done use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("TEAM_LEAD")
@Validated
public class MarkActionAsDoneController {
    private final IMarkActionAsDoneHandler handler;
    /**
     * Initializes MarkActionAsDoneController with its required collaborators.
     *
     * @param handler handler
     */

    public MarkActionAsDoneController(IMarkActionAsDoneHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the mark as done request.
     *
     * @param changeId change aggregate identifier
     * @param actionId action identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Mark an action as done",
            operationId = "markActionAsDone"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Action marked as done.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the mark as done operation.
     *
     * @param changeId change id
     * @param actionId action id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/actions/{actionId}/done")
    public ResponseEntity<Void> markAsDone(@PathVariable UUID changeId,
                                           @PathVariable UUID actionId,
                                           @AuthenticationPrincipal Jwt jwt) {
        String teamLeadId = jwt.getSubject();
        handler.handle(new MarkActionAsDoneCommand(changeId, teamLeadId, actionId));
        return ResponseEntity.noContent().build();
    }
}
