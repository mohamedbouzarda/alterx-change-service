package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.shared.domain.exceptions.DuplicateEntityException;
import org.dxc.changeservice.change.domain.exceptions.MaxAttachmentsExceededException;

import java.util.*;

/**
 * First-class collection: AttachmentCollection.
 * <p>
 * Enforces: max 20 attachments per Change; no duplicate IDs.
 * <p>
 * Optimization: same LinkedHashMap strategy as ActionCollection.
 * - add()      : O(1) size check + O(1) containsKey + O(1) put
 * - remove()   : O(1) remove by key
 * - findById() : O(1) get
 *
 */
public final class AttachmentCollection {

    private static final int MAX_ATTACHMENTS = 20;

    private final Map<UUID, Attachment> store;

    private AttachmentCollection(Map<UUID, Attachment> store) {
        this.store = store;
    }

    /**
     * Creates an empty attachment collection.
     *
     * @return empty collection
     */
    public static AttachmentCollection empty() {
        return new AttachmentCollection(new LinkedHashMap<>());
    }

    /**
     * Creates an attachment collection from the provided attachments.
     *
     * @param attachments attachments to include
     * @return collection containing the attachments in insertion order
     */
    public static AttachmentCollection of(Attachment... attachments) {
        return new AttachmentCollection(validatedAttachments(attachments, Set.of(), 0));
    }

    /**
     * Adds attachments while enforcing the aggregate attachment limit and
     * duplicate identifier rule.
     *
     * @param attachments attachments to add
     */
    public void add(Attachment... attachments) {
        store.putAll(validatedAttachments(attachments, store.keySet(), store.size()));
    }

    /**
     * Removes attachments by entity identity.
     *
     * @param attachments attachments to remove
     */
    public void remove(Attachment... attachments) {
        if (attachments == null)
            throw new InvalidValueObjectException("Attachment must not be null.");
        Arrays.stream(attachments).forEach(attachment -> {
            if (attachment == null)
                throw new InvalidValueObjectException("Attachment must not be null.");
            store.remove(attachment.getId());
        });
    }

    /**
     * Finds an attachment by identifier.
     *
     * @param id attachment identifier
     * @return attachment if present
     */
    public Optional<Attachment> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Returns an immutable list view in insertion order.
     *
     * @return attachment list
     */
    public List<Attachment> toUnmodifiableList() {
        return List.copyOf(store.values());
    }

    /**
     * Returns the number of attachments in the collection.
     *
     * @return attachment count
     */
    public int size() {
        return store.size();
    }

    /**
     * Indicates whether the collection contains no attachments.
     *
     * @return {@code true} when empty
     */
    public boolean isEmpty() {
        return store.isEmpty();
    }

    private static Map<UUID, Attachment> validatedAttachments(
            Attachment[] attachments,
            Set<UUID> unavailableIds,
            int existingCount) {
        if (attachments == null)
            throw new InvalidValueObjectException("Attachment list must not be null.");
        int attemptedSize = existingCount + attachments.length;
        if (attemptedSize > MAX_ATTACHMENTS)
            throw new MaxAttachmentsExceededException(attemptedSize, MAX_ATTACHMENTS);
        Map<UUID, Attachment> validated = new LinkedHashMap<>(Math.max(16, attachments.length * 2));
        Arrays.stream(attachments).forEach(attachment ->
                addValidatedAttachment(attachment, unavailableIds, validated));
        return validated;
    }

    private static void addValidatedAttachment(Attachment attachment,
                                               Set<UUID> unavailableIds,
                                               Map<UUID, Attachment> validated) {
        if (attachment == null)
            throw new InvalidValueObjectException("Attachment must not be null.");
        if (unavailableIds.contains(attachment.getId())
                || validated.put(attachment.getId(), attachment) != null)
            throw new DuplicateEntityException("Attachment", attachment.getId());
    }
}
