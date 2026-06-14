package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Abstract base for all domain exceptions.
 * Never thrown directly — always use a typed subclass.
 */
public abstract class AbstractDomainException extends RuntimeException {
    /**
     * Creates a domain exception with a message.
     *
     * @param message failure message
     */
    protected AbstractDomainException(String message) {
        super(message);
    }

    /**
     * Creates a domain exception with a message and cause.
     *
     * @param message failure message
     * @param cause underlying cause
     */
    protected AbstractDomainException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Returns the HTTP status that adapter layers may use when mapping this
     * domain failure to an API response.
     *
     * @return HTTP status code
     */
    public abstract int getHttpStatus();
}
