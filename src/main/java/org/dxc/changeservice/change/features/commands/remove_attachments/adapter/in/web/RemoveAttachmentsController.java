package org.dxc.changeservice.change.features.commands.remove_attachments.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.remove_attachments.application.RemoveAttachmentsCommand;
import org.dxc.changeservice.change.features.commands.remove_attachments.application.port.in.IRemoveAttachmentsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

/**
 * Web adapter exposing the bulk remove attachments use case.
 */
@Tag(name = "Attachments", description = "Operations for creating and managing change attachments.")
@RequestMapping("/changes/{changeId}/attachments/bulk")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RemoveAttachmentsController {

    private final IRemoveAttachmentsHandler removeAttachmentsHandler;

    public RemoveAttachmentsController(IRemoveAttachmentsHandler removeAttachmentsHandler) {
        this.removeAttachmentsHandler = removeAttachmentsHandler;
    }

    @Operation(
            summary = "Remove multiple attachments from a change in bulk",
            operationId = "removeAttachments"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Attachments removed.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @DeleteMapping
    public ResponseEntity<Void> removeAttachments(@PathVariable UUID changeId,
                                                  @Valid @RequestBody RemoveAttachmentsRequest request,
                                                  @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        removeAttachmentsHandler.handle(new RemoveAttachmentsCommand(changeId, changeLeadId, request.attachmentIds()));
        return ResponseEntity.noContent().build();
    }
}
