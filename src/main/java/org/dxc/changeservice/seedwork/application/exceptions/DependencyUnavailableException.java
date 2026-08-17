package org.dxc.changeservice.seedwork.application.exceptions;

/**
 * Raised when a required upstream dependency cannot complete a request safely.
 */
public final class DependencyUnavailableException extends AbstractApplicationException {

    public DependencyUnavailableException(String dependency) {
        super(dependency + " is temporarily unavailable.");
    }

    @Override
    public int getHttpStatus() {
        return 503;
    }

    @Override
    public String getErrorCode() {
        return "DEPENDENCY_UNAVAILABLE";
    }
}
