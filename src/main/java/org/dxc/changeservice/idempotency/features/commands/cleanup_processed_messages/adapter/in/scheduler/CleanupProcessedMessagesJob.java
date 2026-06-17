package org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.adapter.in.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.CleanupProcessedMessagesCommand;
import org.dxc.changeservice.idempotency.features.commands.cleanup_processed_messages.application.port.in.ICleanupProcessedMessagesHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
/**
 * Inbound adapter that triggers the cleanup processed messages job use case.
 *
 * @author SAADEN Yassin
 */

@Component
@ConditionalOnProperty(
        prefix = "idempotency.retention",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class CleanupProcessedMessagesJob {
    private static final Logger log = LoggerFactory.getLogger(CleanupProcessedMessagesJob.class);

    private final ICleanupProcessedMessagesHandler handler;
    private final int retentionDays;
    /**
     * Initializes CleanupProcessedMessagesJob with its required collaborators.
     *
     * @param handler handler
     * @param retentionDays retention days
     */

    public CleanupProcessedMessagesJob(ICleanupProcessedMessagesHandler handler,
    /**
     * Removes processed idempotency keys older than the retention cutoff.
     */
                                       @Value("${idempotency.retention.days:30}") int retentionDays) {
        this.handler = handler;
        this.retentionDays = retentionDays;
    }

    @Scheduled(cron = "${idempotency.retention.cron:0 0 3 * * ?}",
            zone = "${idempotency.retention.zone:UTC}")
    /**
     * Runs the scheduled cleanup for old processed message records.
     */
    @SchedulerLock(name = "CleanupProcessedMessagesJob", lockAtMostFor = "PT10M", lockAtLeastFor = "PT30S")
    public void cleanupProcessedMessages() {
        long startedAt = System.nanoTime();
        log.info("CleanupProcessedMessagesJob started retentionDays={}", retentionDays);
        try {
            handler.handle(new CleanupProcessedMessagesCommand(retentionDays));
            log.info("CleanupProcessedMessagesJob completed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt));
        } catch (RuntimeException e) {
            log.error("CleanupProcessedMessagesJob failed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt), e);
            throw e;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
