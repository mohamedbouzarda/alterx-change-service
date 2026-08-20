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

    @Override
    public int getHttpStatus() {
        return 409;
    }
}
