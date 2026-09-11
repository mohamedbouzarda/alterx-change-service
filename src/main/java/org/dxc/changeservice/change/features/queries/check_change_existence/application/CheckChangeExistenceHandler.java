package org.dxc.changeservice.change.features.queries.check_change_existence.application;

import org.dxc.changeservice.change.features.queries.check_change_existence.application.port.in.ICheckChangeExistenceHandler;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistence;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for the lightweight Change existence query.
 */
public class CheckChangeExistenceHandler implements ICheckChangeExistenceHandler {

    private final IChangeExistence changeExistence;

    public CheckChangeExistenceHandler(IChangeExistence changeExistence) {
        this.changeExistence = changeExistence;
    }

    @Override
    public void handle(CheckChangeExistenceQuery query) {
        if (!changeExistence.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }
    }
}
