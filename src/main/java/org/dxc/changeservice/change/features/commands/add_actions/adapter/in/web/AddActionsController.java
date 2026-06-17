package org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.add_actions.application.AddActionsCommand;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.in.IAddActionsHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the add actions use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class AddActionsController {
    private final IAddActionsHandler handler;
    /**
     * Initializes AddActionsController with its required collaborators.
     *
     * @param handler handler
     */

    public AddActionsController(IAddActionsHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the add actions request.
     *
     * @param changeId change aggregate identifier
     * @param request request payload
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Create multiple change actions",
            operationId = "addActions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Actions created.", content = @Content(array = @ArraySchema(schema = @Schema(implementation = UUID.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the add actions operation.
     *
     * @param changeId change id
     * @param request request
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/actions/bulk")
    public ResponseEntity<List<UUID>> addActions(@PathVariable UUID changeId,
                                                 @Valid @RequestBody AddActionsRequest request,
                                                 @AuthenticationPrincipal Jwt jwt
    ) {
        String changeLeadId = jwt.getSubject();
        List<UUID> actionsIds = handler.handle(new AddActionsCommand(
                changeId,
                changeLeadId,
                request.actions().stream().map(action -> new AddActionsCommand.ActionCommand(
                        action.title(),
                        action.description(),
                        action.rollbackPlan()
                )).toList()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(actionsIds);
    }
}
