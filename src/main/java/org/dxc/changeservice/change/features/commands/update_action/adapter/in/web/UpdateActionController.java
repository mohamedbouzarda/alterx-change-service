package org.dxc.changeservice.change.features.commands.update_action.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.update_action.application.UpdateActionCommand;
import org.dxc.changeservice.change.features.commands.update_action.application.port.in.IUpdateActionHandler;
import org.springdoc.core.annotations.ParameterObject;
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
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the update action use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Actions", description = "Operations for creating, querying, and managing change actions.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class UpdateActionController {
    private final IUpdateActionHandler updateActionHandler;

    /**
     * Creates a controller for action update requests.
     *
     * @param updateActionHandler application port that updates an action
     */
    public UpdateActionController(IUpdateActionHandler updateActionHandler) {
        this.updateActionHandler = updateActionHandler;
    }

    /**
     * Handles a partial action update request.
     *
     * @param changeId change aggregate identifier
     * @param actionId action identifier
     * @param request request payload
     * @param jwt authenticated user's JWT
     * @return empty HTTP response when the update succeeds
     */
    @Operation(
            summary = "Partially update an action",
            operationId = "partialUpdateAction"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Action partially updated.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the partial update action operation.
     *
     * @param changeId change id value
     * @param actionId action id value
     * @param request request value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @PatchMapping("/{changeId}/actions/{actionId}")
    public ResponseEntity<Void> partialUpdateAction(@PathVariable UUID changeId,
                                                    @PathVariable UUID actionId,
                                                    @Valid @ParameterObject @ModelAttribute UpdateActionRequest request,
                                                    @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        updateActionHandler.handle(new UpdateActionCommand(
                changeId,
                changeLeadId,
                actionId,
                request.title(),
                request.description(),
                request.rollbackPlan()));
        return ResponseEntity.noContent().build();
    }

    /**
     * Handles a full action replacement request.
     *
     * @param changeId change aggregate identifier
     * @param actionId action identifier
     * @param request request payload
     * @param jwt authenticated user's JWT
     * @return empty HTTP response when the replacement succeeds
     */
    @Operation(
            summary = "Replace an action",
            operationId = "updateAction",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Action replaced.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the update action operation.
     *
     * @param changeId change id value
     * @param actionId action id value
     * @param request request value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @PutMapping("/{changeId}/actions/{actionId}")
    public ResponseEntity<Void> updateAction(@PathVariable UUID changeId,
                                             @PathVariable UUID actionId,
                                             @Valid @RequestBody UpdateActionRequest request,
                                             @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        updateActionHandler.handle(new UpdateActionCommand(
                changeId,
                changeLeadId,
                actionId,
                request.title(),
                request.description(),
                request.rollbackPlan()));
        return ResponseEntity.noContent().build();
    }
}
