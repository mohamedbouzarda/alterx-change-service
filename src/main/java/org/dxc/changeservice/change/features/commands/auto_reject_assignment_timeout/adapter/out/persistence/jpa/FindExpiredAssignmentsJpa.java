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

@Repository
/**
 * Outbound adapter supporting the find expired assignments jpa feature.
 *
 * @author SAADEN Yassin
 */
public class FindExpiredAssignmentsJpa implements IFindExpiredAssignments {

    private static final Map<String, String> CHANGE_SORT_FIELDS = Map.of(
            "createdAt", "createdAt",
            "submittedAt", "submittedAt",
            "title", "title",
            "status", "status",
            "riskLevel", "riskLevel",
            "riskScore", "riskScore"
    );

    private static final SortQuery DEFAULT_CHANGE_SORT = SortQuery.desc("createdAt");

    private final IChangeJpaRepository jpaRepository;

    public FindExpiredAssignmentsJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpiredAssignment> findExpiredAssignments(Instant assignedBefore) {
        return jpaRepository.findExpiredAssignmentRows(assignedBefore).stream()
                .map(row -> new ExpiredAssignment((UUID) row[0], (UUID) row[1], (String) row[2]))
                .toList();
    }
}
