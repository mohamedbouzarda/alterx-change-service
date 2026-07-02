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
import org.springframework.jdbc.core.JdbcTemplate;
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
    private final JdbcTemplate jdbcTemplate;
    private final AuditorAware<String> auditorAware;
/**
 * JPA adapter for the change repository operation.
 */

    public ChangeRepositoryJpa(IChangeJpaRepository jpaRepository,
                               JdbcTemplate jdbcTemplate,
                               AuditorAware<String> auditorAware) {
        this.jpaRepository = jpaRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.auditorAware = auditorAware;
    }
    /**
     * Persists the aggregate state.
     *
     * @param change change
     * @return result
     */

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
    /**
     * Handles the delete request.
     *
     * @param changeId change aggregate identifier
     */
    @Override
    public void delete(UUID changeId) {
        ChangeJpaEntity changeJpaEntity = jpaRepository.findById(changeId).orElseThrow(() -> new RuntimeException("Change not found"));
        changeJpaEntity.setDeleted(true);
        changeJpaEntity.setDeletedAt(Instant.now());
        auditorAware.getCurrentAuditor().ifPresent(changeJpaEntity::setDeletedBy);
        jpaRepository.save(changeJpaEntity);
    }
    /**
     * Finds a soft-deleted change that can be restored.
     *
     * @param changeId change aggregate identifier
     * @return result
     */

    @Override
    public Optional<Change> findRestorableById(UUID changeId) {
        return jpaRepository.findRestorableById(changeId)
                .map(ChangeDomainReconstitutor::toDomain);
    }
    /**
     * Persists a restored change aggregate.
     *
     * @param change change
     * @return result
     */

    @Override
    public Change saveRestored(Change change) {
        int updatedRows = jdbcTemplate.update(
                "UPDATE changes SET is_deleted = false, deleted_at = NULL, deleted_by = NULL WHERE id = ? AND is_deleted = true",
                change.getId()
        );
        if (updatedRows == 0) {
            throw new RuntimeException("Restorable change not found");
        }
        return save(change);
    }
    /**
     * Finds an aggregate by its identifier.
     *
     * @param id id
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public Optional<Change> findById(UUID id) {
        return jpaRepository.findByIdWithFullGraph(id).map(ChangeDomainReconstitutor::toDomain);
    }
    /**
     * Finds a change aggregate by its business key.
     *
     * @param key key
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public Optional<Change> findByKey(ChangeKey key) {
        // Uses the EntityGraph variant — avoids N+1 on actions/attachments
        return jpaRepository.findByChangeKeyWithFullGraph(key.value()).map(ChangeDomainReconstitutor::toDomain);
    }
    /**
     * Checks whether a change exists for the given business key.
     *
     * @param key key
     * @return result
     */

    @Override
    @Transactional(readOnly = true)
    public boolean existsByKey(ChangeKey key) {
        return jpaRepository.existsByChangeKey(key.value());
    }

}
