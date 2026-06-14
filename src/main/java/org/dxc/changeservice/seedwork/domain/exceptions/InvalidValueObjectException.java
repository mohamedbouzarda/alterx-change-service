package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when a Value Object is constructed with an invalid value.
 * Replaces raw IllegalArgumentException across all VOs.
 */
public final class InvalidValueObjectException extends AbstractDomainException {
    /**
     * Creates an exception describing the invalid value.
     *
     * @param message failure message
     */
    public InvalidValueObjectException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with invalid value-object input.
     *
     * @return 422 Unprocessable Entity
     */
    /**
     * Returns the http status.
     *
     * @return http status value
     */
    @Override
    public int getHttpStatus() {
        return 422;
    }
}
