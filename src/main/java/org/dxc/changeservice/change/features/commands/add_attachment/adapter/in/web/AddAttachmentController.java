package org.dxc.changeservice.change.features.commands.add_attachment.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.add_attachment.application.AddAttachmentCommand;
import org.dxc.changeservice.change.features.commands.add_attachment.application.port.in.IAddAttachmentHandler;
import org.dxc.changeservice.seedwork.adapter.in.web.validation.annotations.ValidFile;
import org.dxc.changeservice.seedwork.adapter.in.web.utils.MultipartFileUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the add attachment use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Attachments", description = "Operations for creating and managing change attachments.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class AddAttachmentController {
    private final IAddAttachmentHandler addAttachmentHandler;
    /**
     * Creates a AddAttachmentController instance.
     *
     * @param addAttachmentHandler add attachment handler value
     */

    public AddAttachmentController(IAddAttachmentHandler addAttachmentHandler) {
        this.addAttachmentHandler = addAttachmentHandler;
    }
    /**
     * Handles the add attachment request.
     *
     * @param changeId change aggregate identifier
     * @param file file value
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Upload a change attachment",
            operationId = "addAttachment"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Attachment uploaded.", content = @Content(schema = @Schema(implementation = UUID.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the add attachment operation.
     *
     * @param changeId change id value
     * @param file file value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @PostMapping(path = "/{changeId}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UUID> addAttachment(@PathVariable UUID changeId,
                                              @ValidFile @RequestPart("file") MultipartFile file,
                                              @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        String originalFilename = file.getOriginalFilename();
        assert originalFilename != null;
        int dotIndex = originalFilename.lastIndexOf('.');
        String extension = originalFilename.substring(dotIndex + 1).toLowerCase();
        String name = originalFilename.substring(0, dotIndex);
        UUID attachmentId = addAttachmentHandler.handle(new AddAttachmentCommand(
                changeId,
                changeLeadId,
                name,
                extension,
                MultipartFileUtils.getBytesOrThrow(file)
        ));
        return ResponseEntity.status(HttpStatus.CREATED).body(attachmentId);
    }
}