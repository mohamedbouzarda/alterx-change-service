package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for resource not found exception.
 */
public class ResourceNotFoundException extends AbstractApplicationException {
    /**
     * Initializes ResourceNotFoundException with its required collaborators.
     *
     * @param resourceName resource name
     * @param resourceId resource id
     */

    public ResourceNotFoundException(String resourceName, Object resourceId){
        super(String.format("%s with id=[ %s ] was not found.", resourceName, resourceId.toString()));
    }
    /**
     * Initializes ResourceNotFoundException with its required collaborators.
     *
     * @param message message
     */

    public ResourceNotFoundException(String message) {
        super(message);
    }
    /**
     * Returns the http status.
     *
     * @return http status
     */

    @Override
    public int getHttpStatus() {
        return 404;
    }
}
