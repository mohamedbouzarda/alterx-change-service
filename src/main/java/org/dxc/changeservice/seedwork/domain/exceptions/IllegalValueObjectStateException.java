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

    @Override
    public int getHttpStatus() {
        return 500;
    }
}
