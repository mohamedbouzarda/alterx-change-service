package org.dxc.changeservice.change.features.commands.create_change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeCommand;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeResult;
import org.dxc.changeservice.change.features.commands.create_change.application.port.in.ICreateChangeHandler;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the create change use case.
 *
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
public class CreateChangeController {
    private final ICreateChangeHandler handler;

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
            @ApiResponse(responseCode = "201", description = "Change created.", content = @Content(schema = @Schema(implementation = CreateChangeResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping
    public ResponseEntity<CreateChangeResponse> createChange(@Valid @RequestBody CreateChangeRequest request,
                                                             @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        String ownerCampusId = jwt.getClaimAsString("campus_id");
        CreateChangeResult result = handler.handle(new CreateChangeCommand(
                changeLeadId,
                ownerCampusId,
                request.title(),
                request.description(),
                request.clientCampusId(),
                request.probability(),
                request.impactLevel()
        ));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new CreateChangeResponse(result.changeId(), result.changeKey()));
    }
}
