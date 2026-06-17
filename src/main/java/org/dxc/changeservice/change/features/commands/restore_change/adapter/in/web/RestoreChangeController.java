package org.dxc.changeservice.change.features.commands.restore_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.restore_change.application.RestoreChangeCommand;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.in.IRestoreChangeHandler;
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
 * Web adapter exposing the restore change use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RestoreChangeController {
    private final IRestoreChangeHandler handler;
    /**
     * Initializes RestoreChangeController with its required collaborators.
     *
     * @param handler handler
     */

    public RestoreChangeController(IRestoreChangeHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the restore change request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Restore a deleted change",
            operationId = "restoreChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change restored.", content = @Content(schema = @Schema(implementation = UUID.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the restore change operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/restore")
    public ResponseEntity<UUID> restoreChange(
            @PathVariable UUID changeId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String deletedByUserId = jwt.getSubject();
        handler.handle(
                new RestoreChangeCommand(changeId, deletedByUserId)
        );
        return ResponseEntity.ok(changeId);
    }
}
