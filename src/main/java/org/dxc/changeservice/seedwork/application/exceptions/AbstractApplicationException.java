package org.dxc.changeservice.seedwork.application.exceptions;

public abstract class AbstractApplicationException extends RuntimeException {
    protected AbstractApplicationException(String message) {
        super(message);
    }

    protected AbstractApplicationException(String message, Throwable cause) {
        super(message, cause);
    }

    public abstract int getHttpStatus();
}
