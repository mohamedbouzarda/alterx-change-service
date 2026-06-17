package org.dxc.changeservice.change.features.commands.delete_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.delete_change.application.DeleteChangeCommand;
import org.dxc.changeservice.change.features.commands.delete_change.application.port.in.IDeleteChangeHandler;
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
 * Web adapter exposing the delete change use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@Validated
public class DeleteChangeController {
    private final IDeleteChangeHandler handler;
    /**
     * Initializes DeleteChangeController with its required collaborators.
     *
     * @param deleteChangeHandler delete change handler
     */

    public DeleteChangeController(IDeleteChangeHandler deleteChangeHandler) {
        this.handler = deleteChangeHandler;
    }
    /**
     * Handles the delete change request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Delete a change",
            operationId = "deleteChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change deleted.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the delete change operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @DeleteMapping("/{changeId}")
    public ResponseEntity<Void> deleteChange(
            @PathVariable UUID changeId,
            @AuthenticationPrincipal Jwt jwt) {
        String deletedByUserId = jwt.getSubject();
        handler.handle(
                new DeleteChangeCommand(changeId, deletedByUserId)
        );
        return ResponseEntity.noContent().build();
    }
}
