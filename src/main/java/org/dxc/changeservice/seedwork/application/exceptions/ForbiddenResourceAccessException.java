package org.dxc.changeservice.seedwork.application.exceptions;

public class ForbiddenResourceAccessException extends AbstractApplicationException {

    public ForbiddenResourceAccessException(String action, String resource) {
        super(String.format("You are not authorized to perform this %s to this %s", action, resource));
    }

    public ForbiddenResourceAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    @Override
    public int getHttpStatus() {
        return 403;
    }
}
