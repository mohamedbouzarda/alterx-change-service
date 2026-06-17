package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for forbidden resource access exception.
 */
public class ForbiddenResourceAccessException extends AbstractApplicationException {
    /**
     * Initializes ForbiddenResourceAccessException with its required collaborators.
     *
     * @param action action
     * @param resource resource
     */

    public ForbiddenResourceAccessException(String action, String resource) {
        super(String.format("You are not authorized to perform this %s to this %s", action, resource));
    }
    /**
     * Initializes ForbiddenResourceAccessException with its required collaborators.
     *
     * @param message message
     * @param cause cause
     */

    public ForbiddenResourceAccessException(String message, Throwable cause) {
        super(message, cause);
    }
    /**
     * Returns the http status.
     *
     * @return http status
     */

    @Override
    public int getHttpStatus() {
        return 403;
    }
}
