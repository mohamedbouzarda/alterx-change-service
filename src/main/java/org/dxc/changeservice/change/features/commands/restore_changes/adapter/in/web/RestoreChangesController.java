package org.dxc.changeservice.change.features.commands.restore_changes.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.restore_changes.application.RestoreChangesCommand;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.in.IRestoreChangesHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Web adapter exposing the bulk change restoration use case.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes/restore/bulk")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RestoreChangesController {

    private final IRestoreChangesHandler handler;

    public RestoreChangesController(IRestoreChangesHandler handler) {
        this.handler = handler;
    }

    @Operation(
            summary = "Restore multiple deleted changes",
            operationId = "restoreChanges"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Changes restored.", content = @Content(schema = @Schema(implementation = RestoreChangesResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<RestoreChangesResponse> restoreChanges(
            @Valid @RequestBody RestoreChangesRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return ResponseEntity.ok(new RestoreChangesResponse(handler.handle(
                new RestoreChangesCommand(request.changeIds(), jwt.getSubject())
        )));
    }
}
