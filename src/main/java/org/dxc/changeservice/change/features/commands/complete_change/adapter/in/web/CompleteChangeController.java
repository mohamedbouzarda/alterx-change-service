package org.dxc.changeservice.change.features.commands.complete_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.complete_change.application.CompleteChangeCommand;
import org.dxc.changeservice.change.features.commands.complete_change.application.port.in.ICompleteChangeHandler;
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
 * Web adapter exposing the complete change use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@Validated
public class CompleteChangeController {
    private final ICompleteChangeHandler handler;
    /**
     * Initializes CompleteChangeController with its required collaborators.
     *
     * @param handler handler
     */

    public CompleteChangeController(ICompleteChangeHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the complete request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Complete a change",
            operationId = "completeChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change completed.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the complete operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/complete")
    public ResponseEntity<Void> complete(@PathVariable UUID changeId, @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        handler.handle(new CompleteChangeCommand(changeId, changeLeadId));
        return ResponseEntity.noContent().build();
    }
}