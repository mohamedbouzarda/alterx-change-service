package org.dxc.changeservice.change.features.commands.add_attachments.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.add_attachments.application.AddAttachmentsCommand;
import org.dxc.changeservice.change.features.commands.add_attachments.application.port.in.IAddAttachmentsHandler;
import org.dxc.changeservice.seedwork.adapter.in.web.validation.annotations.ValidFiles;
import org.dxc.changeservice.seedwork.adapter.in.web.utils.MultipartFileUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Arrays;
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
 * Web adapter exposing the add attachments use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Attachments", description = "Operations for creating and managing change attachments.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class AddAttachmentsController {
    private final IAddAttachmentsHandler handler;
    /**
     * Creates a AddAttachmentsController instance.
     *
     * @param handler handler value
     */

    public AddAttachmentsController(IAddAttachmentsHandler handler) {
        this.handler = handler;
    }
    /**
     * Handles the add attachments request.
     *
     * @param changeId change aggregate identifier
     * @param files files value
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Upload multiple change attachments",
            operationId = "addAttachments"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Attachments uploaded.", content = @Content(array = @ArraySchema(schema = @Schema(implementation = UUID.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the add attachments operation.
     *
     * @param changeId change id value
     * @param files files value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @PostMapping(path = "/{changeId}/attachments/bulk", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<List<UUID>> addAttachments(@PathVariable UUID changeId,
                                                     @ValidFiles @RequestPart("files") MultipartFile[] files,
                                                     @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        List<AddAttachmentsCommand.AttachmentItem> items = Arrays.stream(files).map(file -> {
            String originalFilename = file.getOriginalFilename();
            assert originalFilename != null;
            int dotIndex = originalFilename.lastIndexOf('.');
            String extension = originalFilename.substring(dotIndex + 1).toLowerCase();
            String name = originalFilename.substring(0, dotIndex);
            return new AddAttachmentsCommand.AttachmentItem(
                    name,
                    extension,
                    MultipartFileUtils.getBytesOrThrow(file)
            );
        }).toList();
        List<UUID> attachmentsIds = handler.handle(new AddAttachmentsCommand(changeId, changeLeadId, items));
        return ResponseEntity.status(HttpStatus.CREATED).body(attachmentsIds);
    }
}