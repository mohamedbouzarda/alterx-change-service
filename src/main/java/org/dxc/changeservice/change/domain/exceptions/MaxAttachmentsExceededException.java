package org.dxc.changeservice.change.domain.exceptions;

import org.dxc.changeservice.seedwork.domain.exceptions.AbstractDomainException;

/**
 * Thrown when adding an attachment would exceed the allowed maximum.
 *
 * @author SAADEN Yassin
 */
public final class MaxAttachmentsExceededException extends AbstractDomainException {
    /**
     * Creates an exception describing the attempted attachment count.
     *
     * @param attempted attempted attachment count after the add operation
     * @param max maximum allowed attachment count
     */
    public MaxAttachmentsExceededException(int attempted, int max) {
        super("Cannot add attachment: limit is " + max + " per Change, attempted size would be " + attempted + ".");
    }

    /**
     * Returns the HTTP status associated with this validation error.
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
