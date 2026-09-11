package org.dxc.changeservice.change.features.queries.get_change_attachments.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.dtos.AttachmentResponse;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.GetChangeAttachmentsQuery;
import org.dxc.changeservice.change.features.queries.get_change_attachments.application.port.in.IGetChangeAttachmentsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.dxc.changeservice.shared.adapter.in.web.utils.WebPaginationMapper;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Web adapter for attachment metadata scoped to a single Change.
 */
@Tag(name = "Attachments", description = "Operations for reading and managing change attachments.")
@RestController
@RequestMapping("/changes/{changeId}")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetChangeAttachmentsController {

    private final IGetChangeAttachmentsHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetChangeAttachmentsController(
            IGetChangeAttachmentsHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }

    @Operation(summary = "List attachment metadata for a change", operationId = "listChangeAttachments")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Attachments retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Change was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/attachments")
    public ResponseEntity<PageResponse<AttachmentResponse>> list(
            @PathVariable UUID changeId,
            @RequestParam(defaultValue = "0") @Min(0) Integer page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) Integer size,
            @RequestParam(required = false) List<String> sort,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        accessAuthorizer.authorizeChangeId(jwt, authentication, changeId);
        return ResponseEntity.ok(handler.handle(new GetChangeAttachmentsQuery(
                changeId,
                WebPaginationMapper.toPageQuery(page, size, sort)
        )));
    }
}
