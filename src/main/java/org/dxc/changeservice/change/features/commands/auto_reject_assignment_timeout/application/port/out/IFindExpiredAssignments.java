package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.out;

import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.ExpiredAssignment;

import java.time.Instant;
import java.util.List;

/**
 * Feature port for the find expired assignments use case.
 *
 */
public interface IFindExpiredAssignments {
    List<ExpiredAssignment> findExpiredAssignments(Instant cutoff);
}
