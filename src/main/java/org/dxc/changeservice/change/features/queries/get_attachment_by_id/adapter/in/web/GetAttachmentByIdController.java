package org.dxc.changeservice.change.features.queries.get_attachment_by_id.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.GetAttachmentByIdQuery;
import org.dxc.changeservice.change.features.queries.get_attachment_by_id.application.port.in.IGetAttachmentByIdHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.UUID;

/**
 * Web adapter for downloading change attachment content by attachment ID.
 */
@Tag(name = "Attachments", description = "Operations for reading and managing change attachments.")
@RestController
@RequestMapping("/changes/{changeId}/attachments/{attachmentId}")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetAttachmentByIdController {

    private final IGetAttachmentByIdHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetAttachmentByIdController(
            IGetAttachmentByIdHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }

    @Operation(
            summary = "Download attachment content by ID",
            description = "Redirects to a temporary signed object-storage download URL with attachment Content-Disposition.",
            operationId = "getAttachmentById"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "307", description = "Temporary redirect to signed download URL."),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Change or Attachment was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<Void> get(
            @PathVariable UUID changeId,
            @PathVariable UUID attachmentId,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        String downloadUrl = handler.handle(new GetAttachmentByIdQuery(changeId, attachmentId));
        return ResponseEntity.status(HttpStatus.TEMPORARY_REDIRECT)
                .cacheControl(CacheControl.noStore())
                .location(URI.create(downloadUrl))
                .build();
    }
}
