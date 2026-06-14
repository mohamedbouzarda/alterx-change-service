package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for resource not found exception.
 */
public class ResourceNotFoundException extends AbstractApplicationException {
    /**
     * Creates a ResourceNotFoundException instance.
     *
     * @param resourceName resource name value
     * @param resourceId resource id value
     */

    public ResourceNotFoundException(String resourceName, Object resourceId){
        super(String.format("%s with id=[ %s ] was not found.", resourceName, resourceId.toString()));
    }
    /**
     * Creates a ResourceNotFoundException instance.
     *
     * @param message message value
     */

    public ResourceNotFoundException(String message) {
        super(message);
    }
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
