package org.dxc.changeservice.seedwork.application.exceptions;

public class ResourceNotFoundException extends AbstractApplicationException {

    public ResourceNotFoundException(String resourceName, Object resourceId){
        super(String.format("%s with id=[ %s ] was not found.", resourceName, resourceId.toString()));
    }

    public ResourceNotFoundException(String message) {
        super(message);
    }

    @Override
    public int getHttpStatus() {
        return 404;
    }
}
