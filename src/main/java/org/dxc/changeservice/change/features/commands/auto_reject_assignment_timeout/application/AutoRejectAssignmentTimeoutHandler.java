package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.in.IAutoRejectAssignmentTimeoutHandler;
import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.out.IFindExpiredAssignments;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Application handler for the auto reject assignment timeout use case.
 *
 * @author SAADEN Yassin
 */
public class AutoRejectAssignmentTimeoutHandler implements IAutoRejectAssignmentTimeoutHandler {

    private final IChangeRepository changeRepository;
    private final IFindExpiredAssignments findExpiredAssignments;
    private final IEventPublisher eventPublisher;
    /**
     * Initializes AutoRejectAssignmentTimeoutHandler with its required collaborators.
     *
     * @param changeRepository change repository
     * @param eventPublisher event publisher
     * @param findExpiredAssignments find expired assignments
     */

    public AutoRejectAssignmentTimeoutHandler(IChangeRepository changeRepository,
                                              IEventPublisher eventPublisher,
                                              IFindExpiredAssignments findExpiredAssignments) {
        this.changeRepository = changeRepository;
        this.findExpiredAssignments = findExpiredAssignments;
        this.eventPublisher = eventPublisher;
    }
    /**
     * Executes the application request.
     *
     * @param command command to handle
     */

    @Override
    public void handle(Void command) {
        Instant cutoff = Instant.now().minus(48, ChronoUnit.HOURS);
        List<ExpiredAssignment> expired = findExpiredAssignments.findExpiredAssignments(cutoff);

        if (expired.isEmpty()) {
            return;
        }

        Map<UUID, List<ExpiredAssignment>> byChange = expired.stream()
                .collect(Collectors.groupingBy(ExpiredAssignment::changeId));

        byChange.forEach((changeId, assignments) -> {
            Change change = changeRepository.findById(changeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Change", changeId));
            assignments.forEach(expiredAssignment ->
                    change.autoRejectAssignmentTimeout(expiredAssignment.actionId(), TeamLeadId.of(expiredAssignment.teamLeadId())));
            changeRepository.save(change);
            eventPublisher.publishAll(change.pullDomainEvents());
        });
    }
}
