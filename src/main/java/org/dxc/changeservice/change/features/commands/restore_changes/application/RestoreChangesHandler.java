package org.dxc.changeservice.change.features.commands.restore_changes.application;

import org.dxc.changeservice.change.domain.events.ChangeRestoredEvent;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.in.IRestoreChangesHandler;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.IRestoreChanges;
import org.dxc.changeservice.change.features.commands.restore_changes.application.port.out.RestoreChangesCandidate;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.domain.events.IDomainEvent;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Application handler for restoring multiple soft-deleted changes.
 */
public class RestoreChangesHandler implements IRestoreChangesHandler {
    private final IRestoreChanges restoreChanges;
    private final IEventPublisher eventPublisher;

    public RestoreChangesHandler(IRestoreChanges restoreChanges, IEventPublisher eventPublisher) {
        this.restoreChanges = restoreChanges;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     * @return handler result
     */
    @Override
    public List<UUID> handle(RestoreChangesCommand command) {
        List<UUID> changeIds = distinctChangeIds(command.changeIds());
        ChangeLeadId restoredByChangeLeadId = ChangeLeadId.of(command.restoredByChangeLeadId());
        Map<UUID, RestoreChangesCandidate> changesById = restoreChanges.findRestorablesByIds(changeIds).stream()
                .collect(Collectors.toMap(RestoreChangesCandidate::changeId, Function.identity()));
        List<RestoreChangesCandidate> changes = changeIds.stream()
                .map(changeId -> requiredChange(changesById, changeId))
                .map(change -> ownedBy(change, restoredByChangeLeadId))
                .toList();

        restoreChanges.restoreByIds(changeIds);
        eventPublisher.publishAll(changes.stream()
                .<IDomainEvent>map(change -> new ChangeRestoredEvent(
                        change.changeId(),
                        ChangeKey.of(change.changeKey()),
                        restoredByChangeLeadId,
                        Instant.now()))
                .toList());
        return changeIds;
    }

    private List<UUID> distinctChangeIds(List<UUID> changeIds) {
        return List.copyOf(new LinkedHashSet<>(changeIds));
    }

    private RestoreChangesCandidate requiredChange(
            Map<UUID, RestoreChangesCandidate> changesById,
            UUID changeId) {
        RestoreChangesCandidate change = changesById.get(changeId);
        if (change == null) {
            throw new ResourceNotFoundException("Change", changeId);
        }
        return change;
    }

    private RestoreChangesCandidate ownedBy(RestoreChangesCandidate change, ChangeLeadId changeLeadId) {
        if (!ChangeLeadId.of(change.changeLeadId()).equals(changeLeadId)) {
            throw new ForbiddenResourceAccessException("restore changes", "change");
        }
        return change;
    }
}
