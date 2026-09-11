package org.dxc.changeservice.change.features.queries.get_change_by_key.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.get_change_by_key.application.GetChangeByKeyQuery;
import org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in.IGetChangeByKeyHandler;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the get change by key use case.
 *
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetChangeByKeyController {
    private final IGetChangeByKeyHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetChangeByKeyController(
            IGetChangeByKeyHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }
    /**
     * Returns the by key.
     *
     * @param key change business key
     * @return by key
     */
    @Operation(
            summary = "Get a change by key",
            operationId = "getChangeByKey"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change retrieved.", content = @Content(schema = @Schema(implementation = ChangeDetailResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/by-key/{key}")
    public ResponseEntity<ChangeDetailResponse> getByKey(
            @PathVariable String key,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        ChangeDetailResponse change = handler.handle(new GetChangeByKeyQuery(key));
        accessAuthorizer.authorize(
                jwt,
                authentication,
                change.id(),
                change.changeLeadId(),
                change.clientCampusId(),
                change.ownerCampusId()
        );
        return ResponseEntity.ok(change);
    }
}
