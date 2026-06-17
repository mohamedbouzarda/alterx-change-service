package org.dxc.changeservice.change.features.commands.add_attachments.application;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.features.commands.add_attachments.application.port.in.IAddAttachmentsHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ForbiddenResourceAccessException;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.application.ports.out.IFileStorage;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Application handler for the add attachments use case.
 *
 * @author SAADEN Yassin
 */
public class AddAttachmentsHandler implements IAddAttachmentsHandler {
    private final IChangeRepository changeRepository;
    private final IEventPublisher eventPublisher;
    private final IFileStorage fileStorage;
    /**
     * Initializes AddAttachmentsHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     * @param fileStorage file storage
     */

    public AddAttachmentsHandler(IChangeRepository changeRepository,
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
    public List<UUID> handle(AddAttachmentsCommand command) {
        Change change = changeRepository.findById(command.changeId())
                .orElseThrow(() -> new ResourceNotFoundException("Change", command.changeId()));

        if (!change.getChangeLeadId().equals(ChangeLeadId.of(command.changeLeadId())))
            throw new ForbiddenResourceAccessException("add attachments", "change");

        Attachment[] attachments = command.attachments().stream().map(
                attachmentItem -> {
                    String storagePath = fileStorage.upload(
                            attachmentItem.fileContent(),
                            attachmentItem.name() + "." + attachmentItem.extension());
                    return Attachment.create(
                            AttachmentName.of(attachmentItem.name()),
                            AttachmentExtension.of(attachmentItem.extension()),
                            storagePath);
                }
        ).toArray(Attachment[]::new);

        change.addAttachments(attachments);
        changeRepository.save(change);
        eventPublisher.publishAll(change.pullDomainEvents());
        return Arrays.stream(attachments).map(Attachment::getId).toList();
    }
}
