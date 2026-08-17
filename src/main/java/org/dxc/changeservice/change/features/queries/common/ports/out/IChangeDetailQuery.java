package org.dxc.changeservice.change.features.queries.common.ports.out;

import org.dxc.changeservice.change.features.queries.common.projections.ChangeDetailProjection;

import java.util.Optional;
import java.util.UUID;

/**
 * Read-side port for retrieving a Change's core detail and child counts.
 */
public interface IChangeDetailQuery {
    Optional<ChangeDetailProjection> findById(UUID changeId);

    Optional<ChangeDetailProjection> findByKey(String changeKey);
}
