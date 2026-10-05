package org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.FilterPendingTeamLeadDecisionsQuery;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.dtos.PendingTeamLeadDecisionResponse;
import org.dxc.changeservice.change.features.queries.filter_pending_team_lead_decisions.application.port.in.IFilterPendingTeamLeadDecisionsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Web adapter exposing the calling Team Lead pending review decisions.
 */
@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes/pending-team-lead-decisions")
@RolesAllowed("TEAM_LEAD")
@RestController
@Validated
public class FilterPendingTeamLeadDecisionsController {
    private final IFilterPendingTeamLeadDecisionsHandler handler;

    public FilterPendingTeamLeadDecisionsController(IFilterPendingTeamLeadDecisionsHandler handler) {
        this.handler = handler;
    }

    /**
     * Lists the caller own review assignments that are still awaiting a decision.
     * The Team Lead is always the token subject; no identifier is accepted from the client.
     *
     * @param request pagination parameters
     * @param jwt authenticated Team Lead JWT
     * @return one page of pending assignments, oldest first
     */
    @Operation(
            summary = "List the authenticated team lead review decisions awaiting an answer",
            operationId = "listPendingTeamLeadDecisions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pending decisions retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not a team lead.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<PendingTeamLeadDecisionResponse>> listPending(
            @Valid @ParameterObject @ModelAttribute FilterPendingTeamLeadDecisionsRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(handler.handle(new FilterPendingTeamLeadDecisionsQuery(
                jwt.getSubject(),
                PageQuery.of(request.page(), request.size()))));
    }
}
