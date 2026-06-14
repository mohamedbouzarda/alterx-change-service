package org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.GetChangesAssignedToMeQuery;
import org.dxc.changeservice.change.features.queries.get_changes_assigned_to_me.application.port.in.IGetChangesAssignedToMeHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.springframework.http.ResponseEntity;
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
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the get changes assigned to me use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("TEAM_LEAD")
@Validated
public class GetChangesAssignedToMeController {
    private final IGetChangesAssignedToMeHandler handler;
    /**
     * Creates a GetChangesAssignedToMeController instance.
     *
     * @param handler handler value
     */

    public GetChangesAssignedToMeController(IGetChangesAssignedToMeHandler handler) {
        this.handler = handler;
    }
    /**
     * Returns the assigned to me.
     *
     * @param page page value
     * @param size size value
     * @param jwt authenticated user JWT
     * @return assigned to me value
     */

    @Operation(
            summary = "Get changes assigned to the authenticated team lead",
            operationId = "getChangesAssignedToMe"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assigned changes retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the get assigned to me operation.
     *
     * @param page page value
     * @param size size value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @GetMapping("/assigned-to-me")
    public ResponseEntity<PageResponse<ChangeSummaryResponse>> getAssignedToMe(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(handler.handle(
                new GetChangesAssignedToMeQuery(jwt.getSubject(), PageQuery.of(page, size))));
    }
}