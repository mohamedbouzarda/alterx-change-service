package org.dxc.changeservice.change.features.queries.shared.application.ports.out;

import java.util.UUID;

/**
 * Read-side port for checking whether an active Change exists.
 */
public interface IChangeExistenceQuery {

    /**
     * Checks whether an active Change has the supplied identifier.
     *
     * @param changeId Change aggregate identifier
     * @return {@code true} when the Change exists and is not soft deleted
     */
    boolean existsById(UUID changeId);
}
