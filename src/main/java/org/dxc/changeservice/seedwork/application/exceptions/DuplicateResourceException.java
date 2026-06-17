package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for duplicate resource exception.
 */
public class DuplicateResourceException extends AbstractApplicationException {
    /**
     * Initializes DuplicateResourceException with its required collaborators.
     *
     * @param resourceName resource name
     * @param resourceId resource id
     */

    public DuplicateResourceException(String resourceName, Object resourceId) {
        super(String.format("%s with info=[ %s ] already exists", resourceName, resourceId));
    }
    /**
     * Initializes DuplicateResourceException with its required collaborators.
     *
     * @param message message
     */

    public DuplicateResourceException(String message) {
        super(message);
    }
    /**
     * Returns the http status.
     *
     * @return http status
     */

    @Override
    public int getHttpStatus() {
        return 409;
    }
}
