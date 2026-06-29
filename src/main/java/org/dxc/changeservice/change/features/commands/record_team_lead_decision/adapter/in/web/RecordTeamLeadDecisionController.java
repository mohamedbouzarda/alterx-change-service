package org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.RecordTeamLeadDecisionCommand;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.application.port.in.IRecordTeamLeadDecisionHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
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
/**
 * Web adapter exposing the record team lead decision use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Review Assignments", description = "Operations for assigning team leads and recording review decisions.")
@RequestMapping("/changes")
@RolesAllowed("TEAM_LEAD")
@RestController
@Validated
public class RecordTeamLeadDecisionController {
    private final IRecordTeamLeadDecisionHandler recordTeamLeadDecisionHandler;
    /**
     * Performs the record team lead decision controller operation.
     *
     * @param recordTeamLeadDecisionHandler record team lead decision handler
     *
     */

    public RecordTeamLeadDecisionController(IRecordTeamLeadDecisionHandler recordTeamLeadDecisionHandler) {
        this.recordTeamLeadDecisionHandler = recordTeamLeadDecisionHandler;
    }
    /**
     * Handles the record decision request.
     *
     * @param changeId change aggregate identifier
     * @param actionId action identifier
     * @param request request payload
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Record a team lead review decision",
            operationId = "recordTeamLeadDecision"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Team lead decision recorded.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the record decision operation.
     *
     * @param changeId change id
     * @param actionId action id
     * @param request request
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/actions/{actionId}/team-lead-decision")
    public ResponseEntity<Void> recordDecision(@PathVariable UUID changeId,
                                               @PathVariable UUID actionId,
                                               @Valid @RequestBody RecordTeamLeadDecisionRequest request,
                                               @AuthenticationPrincipal Jwt jwt) {
        String teamLeadId = jwt.getSubject();
        recordTeamLeadDecisionHandler.handle(new RecordTeamLeadDecisionCommand(
                changeId,
                actionId,
                teamLeadId,
                request.decision(),
                request.justification()));
        return ResponseEntity.noContent().build();
    }
}
