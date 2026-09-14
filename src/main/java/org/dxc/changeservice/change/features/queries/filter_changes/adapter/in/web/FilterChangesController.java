package org.dxc.changeservice.change.features.queries.filter_changes.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.domain.enums.*;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_changes.application.FilterChangesQuery;
import org.dxc.changeservice.change.features.queries.filter_changes.application.port.in.IFilterChangesHandler;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeSummaryResponse;
import org.dxc.changeservice.shared.adapter.in.web.utils.WebPaginationMapper;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.springdoc.core.annotations.ParameterObject;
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
 * Web adapter exposing the filter changes use case.
 *
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed({"CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "INCIDENT_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER"})
@Validated
public class FilterChangesController {
    private final IFilterChangesHandler handler;
    private final ChangeReadAccessAuthorizer accessAuthorizer;

    public FilterChangesController(
            IFilterChangesHandler handler,
            ChangeReadAccessAuthorizer accessAuthorizer
    ) {
        this.handler = handler;
        this.accessAuthorizer = accessAuthorizer;
    }
    @Operation(
            summary = "List changes",
            operationId = "listChanges"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Changes retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to perform this operation.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced resource was not found.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<PageResponse<ChangeSummaryResponse>> list(
            @Valid @ParameterObject @ModelAttribute ChangeFilterRequest request,
            @AuthenticationPrincipal Jwt jwt,
            Authentication authentication
    ) {
        ChangeFilter filter = ChangeFilter.builder()
                .status(request.status() != null ? ChangeStatus.valueOf(request.status().toUpperCase()) : null)
                .riskLevel(request.riskLevel() != null ? RiskLevel.valueOf(request.riskLevel().toUpperCase()) : null)
                .riskScoreMin(request.riskScoreMin())
                .riskScoreMax(request.riskScoreMax())
                .probability(request.probability() != null ? Probability.valueOf(request.probability().toUpperCase()) : null)
                .impactLevel(request.impactLevel() != null ? ImpactLevel.valueOf(request.impactLevel().toUpperCase()) : null)
                .changeLeadId(request.changeLeadId())
                .clientCampusId(request.clientCampusId())
                .ownerCampusId(request.ownerCampusId())
                .keyContains(request.keyContains())
                .titleContains(request.titleContains())
                .descriptionContains(request.descriptionContains())
                .createdAfter(request.createdAfter())
                .createdBefore(request.createdBefore())
                .build();
        return ResponseEntity.ok(
                handler.handle(new FilterChangesQuery(
                        filter,
                        WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort()),
                        accessAuthorizer.readScope(jwt, authentication)
                )));
    }
}
