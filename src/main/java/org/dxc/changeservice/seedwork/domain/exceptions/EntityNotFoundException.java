package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when a required entity (Action, Attachment, ReviewAssignment)
 * cannot be found within the Change aggregate.
 */
public final class EntityNotFoundException extends AbstractDomainException {

    /**
     * Creates an exception for a missing entity identifier.
     *
     * @param entityType entity type name
     * @param id missing identifier
     */
    public EntityNotFoundException(String entityType, Object id) {
        super(entityType + " with id=[" + id .toString()+ "] was not found in this Change.");
    }

    /**
     * Creates an exception with a custom missing-entity message.
     *
     * @param message failure message
     */
    public EntityNotFoundException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with a missing aggregate member.
     *
     * @return 404 Not Found
     */
    /**
     * Returns the http status.
     *
     * @return http status value
     */
    @Override
    public int getHttpStatus() {
        return 404;
    }
}
