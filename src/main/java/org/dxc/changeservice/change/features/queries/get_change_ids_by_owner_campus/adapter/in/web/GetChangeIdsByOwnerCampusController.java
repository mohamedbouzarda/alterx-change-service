package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.GetChangeIdsByOwnerCampusQuery;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.in.IGetChangeIdsByOwnerCampusHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Web adapter exposing active Change identifiers by owner campus.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_SERVICE_INTERNAL_CALLER")
@Validated
public class GetChangeIdsByOwnerCampusController {

    private final IGetChangeIdsByOwnerCampusHandler handler;

    public GetChangeIdsByOwnerCampusController(IGetChangeIdsByOwnerCampusHandler handler) {
        this.handler = handler;
    }

    @Operation(
            summary = "Get active change IDs by owner campus",
            operationId = "getChangeIdsByOwnerCampus"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change identifiers retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated caller is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping(value = "/ids", params = "ownerCampusId")
    public ResponseEntity<PageResponse<UUID>> getChangeIds(
            @RequestParam String ownerCampusId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "100") int size) {
        return ResponseEntity.ok(handler.handle(new GetChangeIdsByOwnerCampusQuery(
                ownerCampusId,
                PageQuery.of(page, size))));
    }
}
