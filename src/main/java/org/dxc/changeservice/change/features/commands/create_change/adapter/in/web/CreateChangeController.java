package org.dxc.changeservice.change.features.commands.create_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeCommand;
import org.dxc.changeservice.change.features.commands.create_change.application.port.in.ICreateChangeHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
 * Web adapter exposing the create change use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
public class CreateChangeController {
    private final ICreateChangeHandler handler;
    /**
     * Initializes CreateChangeController with its required collaborators.
     *
     * @param handler handler
     */

    public CreateChangeController(ICreateChangeHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles a request to create a change.
     *
     * @param request request payload
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Create a change",
            operationId = "createChange"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Change created.", content = @Content(schema = @Schema(implementation = UUID.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the create change operation.
     *
     * @param request request
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping
    public ResponseEntity<UUID> createChange(@Valid @RequestBody CreateChangeRequest request,
                                             @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        UUID changeId = handler.handle(new CreateChangeCommand(
                changeLeadId,
                request.title(),
                request.description(),
                request.changeClientCampusId(),
                request.probability(),
                request.impactLevel()
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(changeId);
    }
}
