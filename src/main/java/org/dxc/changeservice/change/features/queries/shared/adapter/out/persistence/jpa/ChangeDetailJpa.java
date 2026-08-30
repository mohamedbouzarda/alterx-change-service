package org.dxc.changeservice.change.features.queries.shared.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeDetailQuery;
import org.dxc.changeservice.change.features.queries.shared.application.projections.ChangeDetailProjection;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

/**
 * JPA adapter for lightweight Change detail reads.
 */
@Repository
public class ChangeDetailJpa implements IChangeDetailQuery {

    private final IChangeJpaRepository changeJpaRepository;

    public ChangeDetailJpa(IChangeJpaRepository changeJpaRepository) {
        this.changeJpaRepository = changeJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChangeDetailProjection> findById(UUID changeId) {
        return changeJpaRepository.findDetailById(changeId);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ChangeDetailProjection> findByKey(String changeKey) {
        return changeJpaRepository.findDetailByChangeKey(changeKey);
    }
}
