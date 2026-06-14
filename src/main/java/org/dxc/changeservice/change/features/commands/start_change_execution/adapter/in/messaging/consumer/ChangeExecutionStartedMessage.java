package org.dxc.changeservice.change.features.commands.start_change_execution.adapter.in.messaging.consumer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.dxc.changeservice.change.domain.policy.DomainConstraints;

import java.time.Instant;


/**
 * Inbound adapter that triggers the change execution started message use case.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 *
 */
public record ChangeExecutionStartedMessage(
        @NotNull(message = "Execution started event ID must not be null.")
        @NotBlank(message = "Execution started event ID must not be blank.")
        String eventId,
        @NotNull(message = DomainConstraints.CHANGE_ID_NOT_NULL_MESSAGE)
        @NotBlank(message = DomainConstraints.CHANGE_ID_NOT_BLANK_MESSAGE)
        String changeId,
        @NotNull(message = "Execution started occurrence time must not be null.")
        Instant occurredOn
) {
}
