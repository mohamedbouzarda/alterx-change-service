package org.dxc.changeservice.change.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IReviewAssignmentJpaRepository;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeTeamLeadAssignment;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * JPA-backed lookup for the current Team Lead assignment access fact.
 */
@Repository
public class ChangeTeamLeadAssignmentJpa implements IChangeTeamLeadAssignment {

    private final IReviewAssignmentJpaRepository reviewAssignmentRepository;

    public ChangeTeamLeadAssignmentJpa(IReviewAssignmentJpaRepository reviewAssignmentRepository) {
        this.reviewAssignmentRepository = reviewAssignmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasCurrentAssignment(UUID changeId, String teamLeadId) {
        return reviewAssignmentRepository.existsCurrentByChangeIdAndTeamLeadId(changeId, teamLeadId);
    }
}
