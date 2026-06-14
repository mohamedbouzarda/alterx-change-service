package org.dxc.changeservice.change.features.commands.mark_change_as_scheduled.adapter.in.messaging;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

/**
 * Inbound adapter that triggers the schedule confirmed message use case.
 *
 * @param eventId integration event identifier
 * @param changeId change aggregate identifier
 * @param scheduleId schedule identifier from scheduler-service
 * @param occurredOn event occurrence timestamp
 * @author SAADEN Yassin
 *
 */
public record ScheduleConfirmedMessage(
        @NotNull(message = "Schedule confirmed event ID must not be null.")
        @NotBlank(message = "Schedule confirmed event ID must not be blank.")
        String eventId,
        @NotNull(message = "Change ID must not be null.")
        @NotBlank(message = "Change ID must not be blank.")
        String changeId,
        @NotNull(message = "Schedule ID must not be null.")
        @NotBlank(message = "Schedule ID must not be blank.")
        String scheduleId,
        @NotNull(message = "Schedule confirmed occurrence time must not be null.")
        Instant occurredOn
) {
}
