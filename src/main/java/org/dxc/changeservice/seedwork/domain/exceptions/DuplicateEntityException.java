package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when an entity that already exists is added to a collection
 * that enforces uniqueness (ActionCollection, AttachmentCollection,
 * ReviewAssignmentCollection).
 *
 * Replaces every inline  new ChangeDomainException("...") {}  anti-pattern.
 */
public final class DuplicateEntityException extends AbstractDomainException {

    /**
     * Creates an exception for a duplicate entity identifier.
     *
     * @param entityType entity type name
     * @param id duplicate identifier
     */
    public DuplicateEntityException(String entityType, Object id) {
        super(entityType + " with id=[" + id + "] already exists in this aggregate.");
    }

    /**
     * Creates an exception with a custom duplicate message.
     *
     * @param message failure message
     */
    public DuplicateEntityException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with duplicate aggregate content.
     *
     * @return 409 Conflict
     */
    /**
     * Returns the http status.
     *
     * @return http status value
     */
    @Override
    public int getHttpStatus() {
        return 409;
    }
}
