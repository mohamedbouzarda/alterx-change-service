package org.dxc.changeservice.change.domain.exceptions;

import org.dxc.changeservice.seedwork.domain.exceptions.AbstractDomainException;

/**
 * Thrown when an action assignment operation cannot find or use the expected
 * pending review assignment.
 *
 * @author SAADEN Yassin
 */
public class InvalidAssignmentStateException extends AbstractDomainException {

    /**
     * Creates an exception describing the invalid assignment state.
     *
     * @param message domain-specific failure message
     */
    public InvalidAssignmentStateException(String message) {
        super(message);
    }

    /**
     * Returns the HTTP status associated with this domain error.
     *
     * @return current mapped status value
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
