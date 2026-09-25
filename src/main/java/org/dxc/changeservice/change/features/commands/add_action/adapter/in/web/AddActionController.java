package org.dxc.changeservice.change.features.commands.add_action.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.add_action.application.AddActionCommand;
import org.dxc.changeservice.change.features.commands.add_action.application.port.in.IAddActionHandler;
import org.springframework.http.HttpStatus;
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
import org.dxc.changeservice.change.features.commands.add_action.application.AddActionResult;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the add action use case.
 *
 */
@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RequestMapping("/changes/{changeId}/actions")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class AddActionController {
    private final IAddActionHandler handler;

    public AddActionController(IAddActionHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the add action request.
     *
     * @param changeId change aggregate identifier
     * @param request request payload
     * @param jwt authenticated user JWT
     * @return HTTP response
     */
    @Operation(
            summary = "Create a change action",
            operationId = "addAction"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Action created.", content = @Content(schema = @Schema(implementation = AddActionResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<AddActionResponse> addAction(@PathVariable UUID changeId,
                                                       @Valid @RequestBody AddActionRequest request,
                                                       @AuthenticationPrincipal Jwt jwt
    ) {
        String changeLeadId = jwt.getSubject();
        AddActionResult result = handler.handle(new AddActionCommand(
                changeId,
                changeLeadId,
                request.title(),
                request.description(),
                request.rollbackPlan()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(new AddActionResponse(result.actionId(), result.actionKey()));
    }
}
