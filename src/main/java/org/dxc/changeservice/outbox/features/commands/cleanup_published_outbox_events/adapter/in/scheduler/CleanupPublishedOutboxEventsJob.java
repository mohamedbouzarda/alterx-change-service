package org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.adapter.in.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.CleanupPublishedOutboxEventsCommand;
import org.dxc.changeservice.outbox.features.commands.cleanup_published_outbox_events.application.port.in.ICleanupPublishedOutboxEventsHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
/**
 * Inbound adapter that triggers the cleanup published outbox events job use case.
 *
 * @author SAADEN Yassin
 */

@Component
@ConditionalOnProperty(
        prefix = "outbox.retention",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class CleanupPublishedOutboxEventsJob {
    private static final Logger log = LoggerFactory.getLogger(CleanupPublishedOutboxEventsJob.class);

    private final ICleanupPublishedOutboxEventsHandler handler;
    private final int retentionDays;
    /**
     * Initializes CleanupPublishedOutboxEventsJob with its required collaborators.
     *
     * @param handler handler
     * @param retentionDays retention days
     */

    public CleanupPublishedOutboxEventsJob(ICleanupPublishedOutboxEventsHandler handler,
    /**
     * Removes published outbox events older than the retention cutoff.
     */
                                           @Value("${outbox.retention.days:14}") int retentionDays) {
        this.handler = handler;
        this.retentionDays = retentionDays;
    }

    @Scheduled(cron = "${outbox.retention.cron:0 30 2 * * ?}",
            zone = "${outbox.retention.zone:UTC}")
    /**
     * Runs the scheduled cleanup for published outbox events.
     */
    @SchedulerLock(name = "CleanupPublishedOutboxEventsJob", lockAtMostFor = "PT10M", lockAtLeastFor = "PT30S")
    public void cleanupPublishedOutboxEvents() {
        long startedAt = System.nanoTime();
        log.info("CleanupPublishedOutboxEventsJob started retentionDays={}", retentionDays);
        try {
            handler.handle(new CleanupPublishedOutboxEventsCommand(retentionDays));
            log.info("CleanupPublishedOutboxEventsJob completed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt));
        } catch (RuntimeException e) {
            log.error("CleanupPublishedOutboxEventsJob failed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt), e);
            throw e;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
