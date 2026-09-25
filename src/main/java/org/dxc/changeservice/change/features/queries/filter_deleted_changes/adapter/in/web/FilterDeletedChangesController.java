package org.dxc.changeservice.change.features.queries.filter_deleted_changes.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.DeletedChangeFilter;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.FilterDeletedChangesQuery;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.in.IFilterDeletedChangesHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.ErrorResponse;
import org.dxc.changeservice.shared.adapter.in.web.utils.WebPaginationMapper;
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
 * Web adapter listing only Changes deleted by the authenticated Change Lead.
 */
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
@Validated
public class FilterDeletedChangesController {
    private final IFilterDeletedChangesHandler handler;

    public FilterDeletedChangesController(IFilterDeletedChangesHandler handler) {
        this.handler = handler;
    }

    @Operation(summary = "List deleted changes", operationId = "listDeletedChanges")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Deleted Changes retrieved.", content = @Content(schema = @Schema(implementation = PageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request.", content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Authenticated user is not authorized to view Trash.", content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    @GetMapping("/deleted")
    public ResponseEntity<PageResponse<DeletedChangeSummaryResponse>> listDeleted(
            @Valid @ParameterObject @ModelAttribute DeletedChangeFilterRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        DeletedChangeFilter filter = new DeletedChangeFilter(
                enumValue(request.status(), ChangeStatus.class),
                enumValue(request.riskLevel(), RiskLevel.class),
                request.riskScoreMin(), request.riskScoreMax(),
                enumValue(request.probability(), Probability.class),
                enumValue(request.impactLevel(), ImpactLevel.class),
                request.clientCampusId(), request.ownerCampusId(), request.keyContains(),
                request.titleContains(), request.descriptionContains(), request.createdAfter(),
                request.createdBefore(), request.deletedAfter(), request.deletedBefore());
        return ResponseEntity.ok(handler.handle(new FilterDeletedChangesQuery(
                filter,
                WebPaginationMapper.toPageQuery(request.page(), request.size(), request.sort()),
                jwt.getSubject())));
    }

    private static <E extends Enum<E>> E enumValue(String value, Class<E> enumType) {
        return value == null ? null : Enum.valueOf(enumType, value.toUpperCase());
    }
}
