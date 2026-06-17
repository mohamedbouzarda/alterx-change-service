package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.in.scheduler;

import net.javacrumbs.shedlock.spring.annotation.SchedulerLock;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.in.IAutoRejectAssignmentTimeoutHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
/**
 * Inbound adapter that triggers the auto reject assignment timeout job use case.
 *
 * @author SAADEN Yassin
 */

@Component
@ConditionalOnProperty(
        prefix = "scheduler.auto-reject-actions",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public class AutoRejectAssignmentTimeoutJob {
    private static final Logger log = LoggerFactory.getLogger(AutoRejectAssignmentTimeoutJob.class);

    private final IAutoRejectAssignmentTimeoutHandler handler;
    /**
     * Initializes AutoRejectAssignmentTimeoutJob with its required collaborators.
     *
     * @param handler handler
     */

    public AutoRejectAssignmentTimeoutJob(IAutoRejectAssignmentTimeoutHandler handler) {
        this.handler = handler;
    }
    /**
     * Triggers automatic rejection for expired team review assignments.
     */

    @Scheduled(fixedDelayString = "${scheduler.auto-reject-actions.delay-ms:100000}")
    @SchedulerLock(name = "ActionReviewTimeoutJob", lockAtMostFor = "PT55S", lockAtLeastFor = "PT30S")
    public void rejectExpiredAssignments() {
        long startedAt = System.nanoTime();
        log.debug("AutoRejectAssignmentTimeoutJob started");
        try {
            handler.handle(null);
            log.debug("AutoRejectAssignmentTimeoutJob completed durationMs={}", elapsedMs(startedAt));
        } catch (RuntimeException e) {
            log.error("AutoRejectAssignmentTimeoutJob failed durationMs={}", elapsedMs(startedAt), e);
            throw e;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
