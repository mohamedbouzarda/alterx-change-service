package org.dxc.changeservice.change.features.queries.get_change_by_id.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.GetChangeByIdQuery;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.springframework.http.ResponseEntity;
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

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "SUPPLIER_MANAGER"})
@Validated
/**
 * Web adapter exposing the get change by id use case.
 *
 * @author SAADEN Yassin
 */
public class GetChangeByIdController {
    private final IGetChangeByIdHandler handler;

    public GetChangeByIdController(IGetChangeByIdHandler handler) {
        this.handler = handler;
    }

    @Operation(
            summary = "Get a change by ID",
            operationId = "getChangeById"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change retrieved.", content = @Content(schema = @Schema(implementation = ChangeDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/{changeId}")
    public ResponseEntity<ChangeDetailResponse> getById(@PathVariable UUID changeId) {
        return ResponseEntity.ok(handler.handle(new GetChangeByIdQuery(changeId)));
    }
}