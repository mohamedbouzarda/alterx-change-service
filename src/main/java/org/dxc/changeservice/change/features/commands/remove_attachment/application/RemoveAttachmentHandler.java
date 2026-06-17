package org.dxc.changeservice.change.features.commands.remove_attachment.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;
import org.dxc.changeservice.change.features.commands.remove_attachment.application.port.in.IRemoveAttachmentHandler;

/**
 * Application handler for the remove attachment use case.
 *
 * @author SAADEN Yassin
 */
public class RemoveAttachmentHandler implements IRemoveAttachmentHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IFileStorage fileStorage;
    /**
     * Initializes RemoveAttachmentHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     * @param fileStorage file storage
     */

    public RemoveAttachmentHandler(IChangeRepository changeRepository,
                                   IEventPublisher eventPublisher,
                                   IFileStorage fileStorage) {
        this.changeRepository = changeRepository;
        this.eventPublisher = eventPublisher;
        this.fileStorage = fileStorage;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(RemoveAttachmentCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("remove attachment", "change");

        String storagePath = change.findAttachmentOrThrow(command.attachmentId())
                .getStoragePath();

        change.removeAttachment(command.attachmentId());
        changeRepository.save(change);
        fileStorage.delete(storagePath);
        eventPublisher.publishAll(change.pullDomainEvents());
    }
}
