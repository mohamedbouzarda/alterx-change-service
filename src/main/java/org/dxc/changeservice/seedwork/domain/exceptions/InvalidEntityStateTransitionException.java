package org.dxc.changeservice.seedwork.domain.exceptions;

/**
 * Thrown when a state-transition method is called on a Change
 * that is not in the required status.
 */
public final class InvalidEntityStateTransitionException extends AbstractDomainException {
    /**
     * Creates an exception describing the rejected state transition.
     *
     * @param message failure message
     */
    public InvalidEntityStateTransitionException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with an invalid transition.
     *
     * @return 409 Conflict
     */
    /**
     * Returns the http status.
     *
     * @return http status value
     */
    @Override
    public int getHttpStatus() {
        return 409;
    }
}
