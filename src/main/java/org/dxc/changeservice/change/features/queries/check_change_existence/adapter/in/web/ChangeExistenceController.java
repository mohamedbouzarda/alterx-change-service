package org.dxc.changeservice.change.features.queries.check_change_existence.adapter.in.web;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.queries.check_change_existence.application.CheckChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.check_change_existence.application.port.in.ICheckChangeExistenceHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * Web adapter that exposes the existence check for a Change resource.
 */
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_SERVICE_INTERNAL_CALLER")
@Tag(name = "Changes", description = "Operations for creating, querying, and managing change lifecycle state.")
public class ChangeExistenceController {

    private final ICheckChangeExistenceHandler checkChangeExistenceHandler;

    public ChangeExistenceController(ICheckChangeExistenceHandler checkChangeExistenceHandler) {
        this.checkChangeExistenceHandler = checkChangeExistenceHandler;
    }

    @Operation(summary = "Check whether a change exists", operationId = "checkChangeExistence")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Change exists.", content = @Content),
            @ApiResponse(responseCode = "403", description = "Authenticated caller is not authorized to perform this operation."),
            @ApiResponse(responseCode = "404", description = "Change was not found.", content = @Content)
    })
    @RequestMapping(value = "/{changeId}", method = RequestMethod.HEAD)
    public ResponseEntity<Void> exists(@PathVariable UUID changeId) {
        checkChangeExistenceHandler.handle(new CheckChangeExistenceQuery(changeId));
        return ResponseEntity.ok().build();
    }
}
