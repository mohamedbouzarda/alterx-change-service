package org.dxc.changeservice.change.features.queries.check_change_existence.application;

import org.dxc.changeservice.change.features.queries.check_change_existence.application.port.in.ICheckChangeExistenceHandler;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;

/**
 * Application handler for the lightweight Change existence query.
 */
public class CheckChangeExistenceHandler implements ICheckChangeExistenceHandler {

    private final IChangeExistenceQuery changeExistenceQuery;

    public CheckChangeExistenceHandler(IChangeExistenceQuery changeExistenceQuery) {
        this.changeExistenceQuery = changeExistenceQuery;
    }

    @Override
    public void handle(CheckChangeExistenceQuery query) {
        if (!changeExistenceQuery.existsById(query.changeId())) {
            throw new ResourceNotFoundException("Change", query.changeId());
        }
    }
}
