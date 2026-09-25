package org.dxc.changeservice.change.features.commands.restore_change.application;

import org.dxc.changeservice.change.domain.events.ChangeRestoredEvent;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.in.IRestoreChangeHandler;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.IRestoreChange;
import org.dxc.changeservice.change.features.commands.restore_change.application.port.out.RestoreChangeCandidate;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Application handler for the restore change use case.
 *
 */
public class RestoreChangeHandler implements IRestoreChangeHandler {
    private final IRestoreChange restoreChange;
    private final IEventPublisher eventPublisher;

    public RestoreChangeHandler(IRestoreChange restoreChange, IEventPublisher eventPublisher) {
        this.restoreChange = restoreChange;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */
    @Override
    public UUID handle(RestoreChangeCommand command) {
        RestoreChangeCandidate change = restoreChange.findRestorableById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        ChangeLeadId restoredByChangeLeadId = ChangeLeadId.of(command.restoredByChangeLeadId());
        if (!ChangeLeadId.of(change.changeLeadId()).equals(restoredByChangeLeadId))
            throw new ForbiddenResourceAccessException("restore change", "change");

        restoreChange.restoreById(change.changeId());
        eventPublisher.publishAll(List.of(new ChangeRestoredEvent(
                change.changeId(),
                ChangeKey.of(change.changeKey()),
                restoredByChangeLeadId,
                Instant.now())));
        return change.changeId();
    }
}
