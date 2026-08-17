package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Base type for application-layer exceptions that expose an HTTP status code.
 */
public abstract class AbstractApplicationException extends RuntimeException {

    /**
     * Creates an application exception with a message.
     *
     * @param message failure message
     */
    protected AbstractApplicationException(String message) {
        super(message);
    }

    /**
     * Creates an application exception with a message and root cause.
     *
     * @param message failure message
     * @param cause underlying failure
     */
    protected AbstractApplicationException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Returns the HTTP status that should represent this application failure.
     *
     * @return HTTP status code
     */
    public abstract int getHttpStatus();

    /**
     * Returns a stable, machine-readable error code when this exception needs
     * a code more specific than its HTTP status.
     *
     * @return explicit error code, or {@code null} to use the status default
     */
    public String getErrorCode() {
        return null;
    }
}
