package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.adapter.in.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.HardDeleteExpiredChangesCommand;
import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.in.IHardDeleteExpiredChangesHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Schedules permanent deletion of soft-deleted changes after their retention period.
 *
 * <p>ShedLock ensures that at most one service instance performs a deletion run at a time.</p>
 */
@Component
@ConditionalOnProperty(
        prefix = "scheduler.hard-delete-changes.retention",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class HardDeleteExpiredChangesJob {
    private static final Logger log = LoggerFactory.getLogger(HardDeleteExpiredChangesJob.class);

    private final IHardDeleteExpiredChangesHandler handler;
    private final int retentionDays;
    public HardDeleteExpiredChangesJob(IHardDeleteExpiredChangesHandler handler,
                                       @Value("${scheduler.hard-delete-changes.retention.days:30}") int retentionDays
    ) {
        this.handler = handler;
        this.retentionDays = retentionDays;
    }

    /**
     * Permanently deletes changes that exceeded the configured soft-delete retention period.
     */
    @Scheduled(cron = "${scheduler.hard-delete-changes.retention.cron:0 0 2 * * ?}",
            zone = "${scheduler.hard-delete-changes.retention.zone:UTC}")
    @SchedulerLock(name = "HardDeleteExpiredChangesJob", lockAtMostFor = "PT10M", lockAtLeastFor = "PT1M")
    public void hardDeleteExpiredChanges() {
        long startedAt = System.nanoTime();
        log.info("HardDeleteExpiredChangesJob started retentionDays={}", retentionDays);
        try {
            handler.handle(new HardDeleteExpiredChangesCommand(retentionDays));
            log.info("HardDeleteExpiredChangesJob completed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt));
        } catch (RuntimeException e) {
            log.error("HardDeleteExpiredChangesJob failed retentionDays={} durationMs={}",
                    retentionDays, elapsedMs(startedAt), e);
            throw e;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
