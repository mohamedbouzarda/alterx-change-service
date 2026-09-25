package org.dxc.changeservice.change.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper.ChangeDomainReconstitutor;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper.ChangeJpaMapper;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper.ChangeJpaUpdater;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.springframework.data.domain.AuditorAware;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
/**
 * Infrastructure adapter for the Change write-side repository.
 */
@Repository
@Transactional
public class ChangeRepositoryJpa implements IChangeRepository {

    private final IChangeJpaRepository jpaRepository;
    private final AuditorAware<String> auditorAware;

    public ChangeRepositoryJpa(IChangeJpaRepository jpaRepository,
                               AuditorAware<String> auditorAware) {
        this.jpaRepository = jpaRepository;
        this.auditorAware = auditorAware;
    }

    @Override
    public Change save(Change change) {
        // 1. Check if the entity already exists in the database
        Optional<ChangeJpaEntity> existingEntityOpt = jpaRepository.findById(change.getId());
        ChangeJpaEntity saved;
        if (existingEntityOpt.isPresent()) {
            // Update the managed entity when the aggregate already exists.
            ChangeJpaEntity existingEntity = existingEntityOpt.get();

            // Overwrite the fields in memory using our new mapper method
            ChangeJpaUpdater.updateJpaEntity(change, existingEntity);

            // Save it. Hibernate sees the existing @Version and issues an UPDATE.
            saved = jpaRepository.save(existingEntity);
        } else {
            // Map a new persistence entity for a new aggregate.
            ChangeJpaEntity newEntity = ChangeJpaMapper.toJpa(change);

            // Save it. Hibernate sees @Version is null and issues an INSERT.
            saved = jpaRepository.save(newEntity);
        }
        return ChangeDomainReconstitutor.toDomain(saved);
    }

    @Override
    public void delete(UUID changeId) {
        ChangeJpaEntity changeJpaEntity = jpaRepository.findById(changeId).orElseThrow(() -> new RuntimeException("Change not found"));
        changeJpaEntity.setDeleted(true);
        changeJpaEntity.setDeletedAt(Instant.now());
        auditorAware.getCurrentAuditor().ifPresent(changeJpaEntity::setDeletedBy);
        jpaRepository.save(changeJpaEntity);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Change> findById(UUID id) {
        return jpaRepository.findByIdWithFullGraph(id).map(ChangeDomainReconstitutor::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Change> findByKey(ChangeKey key) {
        // Uses the EntityGraph variant — avoids N+1 on actions/attachments
        return jpaRepository.findByChangeKeyWithFullGraph(key.value()).map(ChangeDomainReconstitutor::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByKey(ChangeKey key) {
        return jpaRepository.existsByChangeKey(key.value());
    }
}
