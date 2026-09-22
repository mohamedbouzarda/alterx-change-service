package org.dxc.changeservice.change.features.queries.get_change_suggestions.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.GetChangeSuggestionsQuery;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos.ChangeSuggestionResponse;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.in.IGetChangeSuggestionsHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Web adapter exposing the Change autocomplete suggestions query.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class GetChangeSuggestionsController {

    private final IGetChangeSuggestionsHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public GetChangeSuggestionsController(
            IGetChangeSuggestionsHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }

    @Operation(
            summary = "Autocomplete change suggestions",
            operationId = "getChangeSuggestions"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Suggestions retrieved.",
                    content = @Content(array = @ArraySchema(schema = @Schema(implementation = ChangeSuggestionResponse.class)))),
            @ApiResponse(responseCode = "400", description = "Invalid request.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized.",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/suggestions")
    public ResponseEntity<List<ChangeSuggestionResponse>> getSuggestions(
            @RequestParam(name = "q") String q,
            @RequestParam(name = "limit", defaultValue = "5") @Min(1) @Max(10) Integer limit,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        if (q == null || q.trim().length() < 2)
            throw new IllegalArgumentException("Search query 'q' must contain at least 2 characters.");

        ChangeReadScope readScope = accessAuthorizer.readScope(jwt, authentication);
        return ResponseEntity.ok(handler.handle(new GetChangeSuggestionsQuery(q.trim(), limit, readScope)));
    }
}
