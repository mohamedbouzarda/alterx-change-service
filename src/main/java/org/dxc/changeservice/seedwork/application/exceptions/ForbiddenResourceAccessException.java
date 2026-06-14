package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Contract for forbidden resource access exception.
 */
public class ForbiddenResourceAccessException extends AbstractApplicationException {
    /**
     * Creates a ForbiddenResourceAccessException instance.
     *
     * @param action action value
     * @param resource resource value
     */

    public ForbiddenResourceAccessException(String action, String resource) {
        super(String.format("You are not authorized to perform this %s to this %s", action, resource));
    }
    /**
     * Creates a ForbiddenResourceAccessException instance.
     *
     * @param message message value
     * @param cause cause value
     */

    public ForbiddenResourceAccessException(String message, Throwable cause) {
        super(message, cause);
    }
    /**
     * Returns the http status.
     *
     * @return http status value
     */

    @Override
    public int getHttpStatus() {
        return 403;
    }
}
