package org.dxc.changeservice.change.features.commands.remove_attachment.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.remove_attachment.application.RemoveAttachmentCommand;
import org.dxc.changeservice.change.features.commands.remove_attachment.application.port.in.IRemoveAttachmentHandler;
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
 * Web adapter exposing the remove attachment use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Attachments", description = "Operations for creating and managing change attachments.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class RemoveAttachmentController {
    private final IRemoveAttachmentHandler removeAttachmentHandler;
    /**
     * Initializes RemoveAttachmentController with its required collaborators.
     *
     * @param removeAttachmentHandler remove attachment handler
     */

    public RemoveAttachmentController(IRemoveAttachmentHandler removeAttachmentHandler) {
        this.removeAttachmentHandler = removeAttachmentHandler;
    }
    /**
     * Handles the remove attachment request.
     *
     * @param changeId change aggregate identifier
     * @param attachmentId attachment identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Remove an attachment from a change",
            operationId = "removeAttachment"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Attachment removed.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the remove attachment operation.
     *
     * @param changeId change id
     * @param attachmentId attachment id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @DeleteMapping("/{changeId}/attachments/{attachmentId}")
    public ResponseEntity<Void> removeAttachment(@PathVariable UUID changeId,
                                                 @PathVariable UUID attachmentId,
                                                 @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        removeAttachmentHandler.handle(new RemoveAttachmentCommand(changeId, changeLeadId, attachmentId));
        return ResponseEntity.noContent().build();
    }
}
