package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.application.port.out;

/**
 * Output port for the Kafka consumer idempotency store.
 * <p>
 * Guarantees that each unique messageId is processed exactly once,
 * even when Kafka delivers the same message multiple times (at-least-once delivery).
 *
 * @author SAADEN Yassin
 */
public interface ITryMarkAsProcessed {

    /**
     * Attempts to mark a message as processed.
     *
     * @param messageId unique identifier for the message (e.g., topic-changeId)
     * @return false when first seen and safe to process, true when already processed and must be skipped
     */
    boolean tryMarkAsProcessed(String messageId);
}
