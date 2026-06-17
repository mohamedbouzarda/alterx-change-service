package org.dxc.changeservice.change.features.commands.cancel_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.cancel_change.application.CancelChangeCommand;
import org.dxc.changeservice.change.features.commands.cancel_change.application.port.in.ICancelChangeHandler;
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
 * Web adapter exposing the cancel change use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@Validated
public class CancelChangeController {
    private final ICancelChangeHandler cancelChangeHandler;
    /**
     * Initializes CancelChangeController with its required collaborators.
     *
     * @param cancelChangeHandler cancel change handler
     */

    public CancelChangeController(ICancelChangeHandler cancelChangeHandler) {
        this.cancelChangeHandler = cancelChangeHandler;
    }
    /**
     * Handles the cancel change request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Cancel a change",
            operationId = "cancelChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change cancelled.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the cancel change operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/cancel")
    public ResponseEntity<Void> cancelChange(
            @PathVariable UUID changeId,
            @AuthenticationPrincipal Jwt jwt) {
        String cancelledByUserId = jwt.getSubject();
        cancelChangeHandler.handle(
                new CancelChangeCommand(changeId, cancelledByUserId)
        );
        return ResponseEntity.noContent().build();
    }
}
