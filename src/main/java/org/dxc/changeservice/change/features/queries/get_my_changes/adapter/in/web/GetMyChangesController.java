package org.dxc.changeservice.change.features.queries.get_my_changes.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.GetMyChangesQuery;
import org.dxc.changeservice.change.features.queries.get_my_changes.application.port.in.IGetMyChangesHandler;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the get my changes use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@Validated
public class GetMyChangesController {
    private final IGetMyChangesHandler handler;
    /**
     * Creates a GetMyChangesController instance.
     *
     * @param handler handler value
     */

    public GetMyChangesController(IGetMyChangesHandler handler) {
        this.handler = handler;
    }
    /**
     * Returns the my changes.
     *
     * @param page page value
     * @param size size value
     * @param jwt authenticated user JWT
     * @return my changes value
     */

    @Operation(
            summary = "Get changes owned by the authenticated change lead",
            operationId = "getMyChanges"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Owned changes retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Returns the get my changes operation.
     *
     * @param page page value
     * @param size size value
     * @param jwt authenticated user JWT
     *
     * @return result of the operation
     */
    @GetMapping("/my")
    public ResponseEntity<PageResponse<ChangeSummaryResponse>> getMyChanges(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal Jwt jwt) {
        String chaneLeadId = jwt.getSubject();
        return ResponseEntity.ok(handler.handle(
                new GetMyChangesQuery(chaneLeadId, PageQuery.of(page, size))));
    }
}