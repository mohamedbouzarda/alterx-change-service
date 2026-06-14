package org.dxc.changeservice.idempotency.adapter.out.persistence.jpa.repository;

import org.dxc.changeservice.idempotency.adapter.out.persistence.jpa.entities.ProcessedMessageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Contract for processed message jpa repository.
 */
public interface IProcessedMessageJpaRepository
        extends JpaRepository<ProcessedMessageJpaEntity, String> {
}