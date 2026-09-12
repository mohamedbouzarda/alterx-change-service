package org.dxc.changeservice.change.features.commands.remove_actions.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.remove_actions.application.RemoveActionsCommand;
import org.dxc.changeservice.change.features.commands.remove_actions.application.port.in.IRemoveActionsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Web adapter exposing the bulk remove actions use case.
 */
@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RequestMapping("/changes/{changeId}/actions/bulk")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RemoveActionsController {

    private final IRemoveActionsHandler removeActionsHandler;

    public RemoveActionsController(IRemoveActionsHandler removeActionsHandler) {
        this.removeActionsHandler = removeActionsHandler;
    }

    @Operation(
            summary = "Remove multiple actions from a change in bulk",
            operationId = "removeActions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Actions removed.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping
    public ResponseEntity<Void> removeActions(@PathVariable UUID changeId,
                                              @Valid @RequestBody RemoveActionsRequest request,
                                              @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        removeActionsHandler.handle(new RemoveActionsCommand(changeId, changeLeadId, request.actionIds()));
        return ResponseEntity.noContent().build();
    }
}
