package org.dxc.changeservice.change.features.commands.send_to_team_review.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.send_to_team_review.application.SendToTeamReviewCommand;
import org.dxc.changeservice.change.features.commands.send_to_team_review.application.port.in.ISendToTeamReviewHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.dxc.changeservice.seedwork.adapter.in.web.exceptions.ErrorResponse;
/**
 * Web adapter exposing the send to team review use case.
 *
 * @author SAADEN Yassin
 */

@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@RestController
@Validated
public class SendToTeamReviewController {
    private final ISendToTeamReviewHandler sendToTeamReviewHandler;
    /**
     * Initializes SendToTeamReviewController with its required collaborators.
     *
     * @param sendToTeamReviewHandler send to team review handler
     */

    public SendToTeamReviewController(ISendToTeamReviewHandler sendToTeamReviewHandler) {
        this.sendToTeamReviewHandler = sendToTeamReviewHandler;
    }
    /**
     * Handles a request to send a change to team review.
     *
     * @param changeId change aggregate identifier
     * @param jwt authenticated user JWT
     * @return HTTP response
     */

    @Operation(
            summary = "Send a change to team review",
            operationId = "sendToTeamReview"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Change sent to team review.", content = @Content),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    /**
     * Performs the send to team review operation.
     *
     * @param changeId change id
     * @param jwt authenticated user JWT
     *
     * @return the operation result
     */
    @PostMapping("/{changeId}/send-to-team-review")
    public ResponseEntity<Void> sendToTeamReview(@PathVariable UUID changeId,
                                                 @AuthenticationPrincipal Jwt jwt) {
        String changeLeadId = jwt.getSubject();
        sendToTeamReviewHandler.handle(new SendToTeamReviewCommand(changeId, changeLeadId));
        return ResponseEntity.noContent().build();
    }
}
