package org.dxc.changeservice.change.features.commands.add_attachment.application;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.add_attachment.application.port.in.IAddAttachmentHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;


import java.util.UUID;

/**
 * Application handler for the add attachment use case.
 *
 * @author SAADEN Yassin
 */
public class AddAttachmentHandler implements IAddAttachmentHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IFileStorage fileStorage;
    /**
     * Initializes AddAttachmentHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     * @param fileStorage file storage
     */

    public AddAttachmentHandler(IChangeRepository changeRepository,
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
     * @return handler result
     */

    @Override
    public UUID handle(AddAttachmentCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("add attachment", "change");

        String storagePath = fileStorage.upload(
                command.fileContent(),
                command.name() + "." + command.extension());

        Attachment attachment = Attachment.create(
                AttachmentName.of(command.name()),
                AttachmentExtension.of(command.extension()),
                storagePath);

        change.addAttachments(attachment);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
        return attachment.getId();
    }
}
