package org.dxc.changeservice.idempotency.adapter.out.persistence.jpa.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

/**
 * Persistence entity for the idempotency store.
 * A row here means the message has already been successfully processed.
 * The primary key constraint prevents duplicate insertions under concurrent access.
 */
/**
 * JPA entity mapping for processed message persistence.
 */
@Entity
@Table(name = "processed_messages")
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessedMessageJpaEntity {

    @Id
    @Column(name = "message_id", nullable = false, updatable = false, length = 255)
    private String messageId;

    @Column(name = "processed_at", nullable = false, updatable = false)
    private Instant processedAt;
}