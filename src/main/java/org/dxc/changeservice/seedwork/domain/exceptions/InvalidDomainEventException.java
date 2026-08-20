package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when a domain event cannot be created or accepted because its state is
 * invalid.
 */
public class InvalidDomainEventException extends AbstractDomainException {
    /**
     * Creates an exception describing the invalid event.
     *
     * @param message failure message
     */
    public InvalidDomainEventException(String message) {
        super(message);
    }

    @Override
    public int getHttpStatus() {
        return 422;
    }
}
