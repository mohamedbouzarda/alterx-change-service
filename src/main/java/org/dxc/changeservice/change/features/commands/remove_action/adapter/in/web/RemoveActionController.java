package org.dxc.changeservice.change.features.commands.remove_action.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.remove_action.application.RemoveActionCommand;
import org.dxc.changeservice.change.features.commands.remove_action.application.port.in.IRemoveActionHandler;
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
 * Web adapter exposing the remove action use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RemoveActionController {
    private final IRemoveActionHandler removeActionHandler;
    /**
     * Initializes RemoveActionController with its required collaborators.
     *
     * @param removeActionHandler remove action handler
     */

    public RemoveActionController(IRemoveActionHandler removeActionHandler) {
        this.removeActionHandler = removeActionHandler;
    }
    /**
     * Handles the remove action request.
     *
     * @param changeId change aggregate identifier
     * @param actionId action identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Remove an action from a change",
            operationId = "removeAction"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Action removed.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the remove action operation.
     *
     * @param changeId change id
     * @param actionId action id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @DeleteMapping("/{changeId}/actions/{actionId}")
    public ResponseEntity<Void> removeAction(@PathVariable UUID changeId,
                                             @PathVariable UUID actionId,
                                             @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        removeActionHandler.handle(new RemoveActionCommand(changeId, changeLeadId, actionId));
        return ResponseEntity.noContent().build();
    }
}
