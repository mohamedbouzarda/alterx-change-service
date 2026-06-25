package org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application.SubmitToOutsourcingManagerCommand;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.application.port.in.ISubmitToOutsourcingManagerHandler;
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
 * Web adapter exposing the submit to outsourcing manager use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class SubmitToOutsourcingManagerController {
    private final ISubmitToOutsourcingManagerHandler submitToOutsourcingManagerHandler;
    /**
     * Initializes SubmitToOutsourcingManagerController with its required collaborators.
     *
     * @param submitToOutsourcingManagerHandler submit to outsourcing manager handler
     */

    public SubmitToOutsourcingManagerController(ISubmitToOutsourcingManagerHandler submitToOutsourcingManagerHandler) {
        this.submitToOutsourcingManagerHandler = submitToOutsourcingManagerHandler;
    }
    /**
     * Handles the submit to outsourcing manager request.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Submit a change to the outsourcing manager",
            operationId = "submitToOutsourcingManager"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change submitted to the outsourcing manager.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the submit to outsourcing manager operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/submit-to-outsourcing-manager")
    public ResponseEntity<Void> submitToOutsourcingManager(@PathVariable UUID changeId,
                                                        @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        submitToOutsourcingManagerHandler.handle(new SubmitToOutsourcingManagerCommand(changeId, changeLeadId));
        return ResponseEntity.noContent().build();
    }
}
