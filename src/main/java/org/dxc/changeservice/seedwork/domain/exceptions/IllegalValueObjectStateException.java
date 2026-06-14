package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when a value object is valid but accessed in an invalid state.
 */
public class IllegalValueObjectStateException extends AbstractDomainException {

    /**
     * Creates an exception describing the illegal value-object state.
     *
     * @param message failure message
     */
    public IllegalValueObjectStateException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with unexpected value-object state.
     *
     * @return 500 Internal Server Error
     */
    /**
     * Returns the http status.
     *
     * @return http status value
     */
    @Override
    public int getHttpStatus() {
        return 500;
    }
}
