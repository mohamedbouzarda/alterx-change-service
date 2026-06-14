package org.dxc.changeservice.seedwork.application.exceptions;

public class DuplicateResourceException extends AbstractApplicationException {

    public DuplicateResourceException(String resourceName, Object resourceId) {
        super(String.format("%s with info=[ %s ] already exists", resourceName, resourceId));
    }

    public DuplicateResourceException(String message) {
        super(message);
    }

    @Override
    public int getHttpStatus() {
        return 409;
    }
}
