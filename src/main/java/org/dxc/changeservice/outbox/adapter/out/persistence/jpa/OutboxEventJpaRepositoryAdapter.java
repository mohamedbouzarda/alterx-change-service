package org.dxc.changeservice.outbox.adapter.out.persistence.jpa;

import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.entities.OutboxEventJpaEntity;
import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.mapper.OutboxEventMapper;
import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.repository.IOutboxJpaRepository;
import org.dxc.changeservice.outbox.domain.repository.IOutboxEventRepository;
import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;
/**
 * Contract for outbox event jpa repository adapter.
 */

@Repository
@Transactional
public class OutboxEventJpaRepositoryAdapter implements IOutboxEventRepository {

    private final IOutboxJpaRepository jpaRepository;
    /**
     * Creates a OutboxEventJpaRepositoryAdapter instance.
     *
     * @param jpaRepository jpa repository value
     */

    public OutboxEventJpaRepositoryAdapter(IOutboxJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Finds an aggregate by its identifier.
     *
     * @param eventId event id value
     * @return result
     */
    @Override
    @Transactional(readOnly = true)
    public Optional<OutboxEvent> findById(UUID eventId) {
        return jpaRepository.findById(eventId)
                .map(OutboxEventMapper::toDomain);
    }
    /**
     * Persists the aggregate state.
     *
     * @param outboxEvent outbox event value
     * @return result
     */

    @Override
    public OutboxEvent save(OutboxEvent outboxEvent) {
        // 1. Check if the entity already exists in the database
        Optional<OutboxEventJpaEntity> existingEntityOpt = jpaRepository.findById(outboxEvent.getId());
        OutboxEventJpaEntity saved;
        if (existingEntityOpt.isPresent()) {
            // SCENARIO A: It exists. We UPDATE it.
            OutboxEventJpaEntity existingEntity = existingEntityOpt.get();

            // Overwrite the fields in memory using our new mapper method
            OutboxEventMapper.updateJpaEntity(outboxEvent, existingEntity);

            // Save it. Hibernate sees the existing @Version and issues an UPDATE.
            saved = jpaRepository.save(existingEntity);
        } else {
            // SCENARIO B: It does not exist. We INSERT it.
            OutboxEventJpaEntity newEntity = OutboxEventMapper.toJpa(outboxEvent);

            // Save it. Hibernate sees @Version is null and issues an INSERT.
            saved = jpaRepository.save(newEntity);
        }
        return OutboxEventMapper.toDomain(saved);
    }
}
