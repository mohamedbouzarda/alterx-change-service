package org.dxc.changeservice.change.features.commands.submit_action_after_rework.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.SubmitActionAfterReworkCommand;
import org.dxc.changeservice.change.features.commands.submit_action_after_rework.application.port.in.ISubmitActionAfterReworkHandler;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** HTTP adapter for explicitly submitting an edited Action after rework. */
@RestController
@RequestMapping("/changes")
@RolesAllowed("CHANGE_LEAD")
public class SubmitActionAfterReworkController {
    private final ISubmitActionAfterReworkHandler handler;

    public SubmitActionAfterReworkController(ISubmitActionAfterReworkHandler handler) {
        this.handler = handler;
    }

    @PostMapping("/{changeId}/actions/{actionId}/submit-after-rework")
    public ResponseEntity<Void> submit(@PathVariable UUID changeId,
                                       @PathVariable UUID actionId,
                                       @AuthenticationPrincipal Jwt jwt) {
        handler.handle(new SubmitActionAfterReworkCommand(changeId, jwt.getSubject(), actionId));
        return ResponseEntity.noContent().build();
    }
}
