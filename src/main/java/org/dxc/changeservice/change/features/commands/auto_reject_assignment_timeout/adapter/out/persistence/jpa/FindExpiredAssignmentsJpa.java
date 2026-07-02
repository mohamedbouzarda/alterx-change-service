package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.ExpiredAssignment;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.out.IFindExpiredAssignments;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
/**
 * Outbound adapter supporting the find expired assignments jpa feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class FindExpiredAssignmentsJpa implements IFindExpiredAssignments {

    private static final Map<String, String> CHANGE_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "title", "title",
            "changeClientCampusId", "changeClientCampusId",
            "status", "status",
            "riskLevel", "riskLevel",
            "riskScore", "riskScore"
    );

    private static final SortQuery DEFAULT_CHANGE_SORT = SortQuery.desc("createdAt");

    private final IChangeJpaRepository jpaRepository;
    /**
     * Initializes FindExpiredAssignmentsJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public FindExpiredAssignmentsJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Finds team review assignments that exceeded the allowed review window.
     *
     * @param assignedBefore assigned before
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public List<ExpiredAssignment> findExpiredAssignments(Instant assignedBefore) {
        return jpaRepository.findExpiredAssignmentRows(assignedBefore).stream()
                .map(row -> new ExpiredAssignment((UUID) row[0], (UUID) row[1], (String) row[2]))
                .toList();
    }
}
