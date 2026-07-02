package org.dxc.changeservice.change.features.commands.update_change.adapter.in.web;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.update_change.application.UpdateChangeCommand;
import org.dxc.changeservice.change.features.commands.update_change.application.port.in.IUpdateChangeHandler;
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
 * Web adapter exposing the update change use case.
 *
 * @author SAADEN Yassin
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class UpdateChangeController {
    private final IUpdateChangeHandler updateChangeHandler;

    /**
     * Creates a controller for change update requests.
     *
     * @param updateChangeHandler application port that updates a change
     */
    public UpdateChangeController(IUpdateChangeHandler updateChangeHandler) {
        this.updateChangeHandler = updateChangeHandler;
    }

    /**
     * Handles a partial change update request.
     *
     * @param changeId change aggregate identifier
     * @param request request payload
     * @param jwt authenticated user's JWT
     * @return empty HTTP response when the update succeeds
     */
    @Operation(
            summary = "Partially update a change",
            operationId = "partialUpdateChange",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change partially updated.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the partial update change operation.
     *
     * @param changeId change id
     * @param request request
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PatchMapping("/{changeId}")
    public ResponseEntity<Void> partialUpdateChange(@PathVariable UUID changeId,
                                                    @Valid @ParameterObject @ModelAttribute UpdateChangeRequest request,
                                                    @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        updateChangeHandler.handle(new UpdateChangeCommand(
                changeId,
                changeLeadId,
                request.title(),
                request.description(),
                request.changeClientCampusId(),
                request.probability(),
                request.impactLevel()
        ));
        return ResponseEntity.noContent().build();
    }

    /**
     * Handles a full change replacement request.
     *
     * @param changeId change aggregate identifier
     * @param request request payload
     * @param jwt authenticated user's JWT
     * @return empty HTTP response when the replacement succeeds
     */
    @Operation(
            summary = "Replace a change",
            operationId = "updateChange",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change replaced.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the update change operation.
     *
     * @param changeId change id
     * @param request request
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PutMapping("/{changeId}")
    public ResponseEntity<Void> updateChange(@PathVariable UUID changeId,
                                             @Valid @RequestBody UpdateChangeRequest request,
                                             @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        updateChangeHandler.handle(new UpdateChangeCommand(
                changeId,
                changeLeadId,
                request.title(),
                request.description(),
                request.changeClientCampusId(),
                request.probability(),
                request.impactLevel()
        ));
        return ResponseEntity.noContent().build();
    }
}
