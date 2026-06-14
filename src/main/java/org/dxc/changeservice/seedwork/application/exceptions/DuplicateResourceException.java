package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for duplicate resource exception.
 */
public class DuplicateResourceException extends AbstractApplicationException {
    /**
     * Creates a DuplicateResourceException instance.
     *
     * @param resourceName resource name value
     * @param resourceId resource id value
     */

    public DuplicateResourceException(String resourceName, Object resourceId) {
        super(String.format("%s with info=[ %s ] already exists", resourceName, resourceId));
    }
    /**
     * Creates a DuplicateResourceException instance.
     *
     * @param message message value
     */

    public DuplicateResourceException(String message) {
        super(message);
    }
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
