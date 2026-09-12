package org.dxc.changeservice.change.features.commands.remove_attachments.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.remove_attachments.application.port.in.IRemoveAttachmentsHandler;
import org.dxc.changeservice.shared.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.application.ports.out.IEventPublisher;
import org.dxc.changeservice.shared.application.ports.out.IFileStorage;

import java.util.List;
import java.util.UUID;

/**
 * Application handler for removing multiple change attachments in bulk.
 */
public class RemoveAttachmentsHandler implements IRemoveAttachmentsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IFileStorage fileStorage;

    public RemoveAttachmentsHandler(IChangeRepository changeRepository,
                                    IEventPublisher eventPublisher,
                                    IFileStorage fileStorage) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.fileStorage = fileStorage;
    }

    @Override
    public void handle(RemoveAttachmentsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("remove attachments", "change");

        List<String> storagePaths = command.attachmentIds().stream()
                .map(attachmentId -> change.findAttachmentOrThrow(attachmentId).getStoragePath())
                .toList();

        change.removeAttachments(command.attachmentIds().toArray(new UUID[0]));
        changeRepository.save(change);
        storagePaths.forEach(fileStorage::delete);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
