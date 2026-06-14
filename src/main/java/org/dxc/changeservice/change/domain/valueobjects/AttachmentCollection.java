package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.seedwork.domain.exceptions.DuplicateEntityException;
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
 * @author SAADEN Yassin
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
        if (attachments == null) {
            throw new InvalidValueObjectException("Attachment list must not be null.");
        }
        if (attachments.length > MAX_ATTACHMENTS) {
            throw new MaxAttachmentsExceededException(attachments.length, MAX_ATTACHMENTS);
        }
        Map<UUID, Attachment> store = new LinkedHashMap<>(Math.max(16, attachments.length * 2));
        for (Attachment attachment : attachments) {
            if (store.put(attachment.getId(), attachment) != null) {
                throw new DuplicateEntityException("Attachment", attachment.getId());
            }
        }
        return new AttachmentCollection(store);
    }

    /**
     * Adds attachments while enforcing the aggregate attachment limit and
     * duplicate identifier rule.
     *
     * @param attachments attachments to add
     */
    public void add(Attachment... attachments) {
        Arrays.stream(attachments).forEach(
                attachment -> {
                    if (attachment == null) {
                        throw new InvalidValueObjectException("Attachment must not be null.");
                    }
                    if (store.size() >= MAX_ATTACHMENTS) {
                        throw new MaxAttachmentsExceededException(store.size() + 1, MAX_ATTACHMENTS);
                    }
                    if (store.containsKey(attachment.getId())) {
                        throw new DuplicateEntityException("Attachment", attachment.getId());
                    }
                    store.put(attachment.getId(), attachment);
                }
        );
    }

    /**
     * Removes an attachment by entity identity.
     *
     * @param attachment attachment to remove
     */
    public void remove(Attachment attachment) {
        if (attachment == null) {
            throw new InvalidValueObjectException("Attachment must not be null.");
        }
        store.remove(attachment.getId());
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
}
