package org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.out.messaging.producer;

import org.dxc.changeservice.change.domain.events.ActionCompletedEvent;
import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ActionCompletedIntegrationEvent outbound adapter")
class ActionCompletedIntegrationEventTest {

    @Test
    void given_action_completed_when_mapped_then_notification_context_and_recipients_are_preserved() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        ActionCompletedEvent domainEvent = new ActionCompletedEvent(
                changeId, ChangeKey.of("CHG-202607-0001"), Title.of("Change"),
                CampusId.of("campus-1"), CampusId.of("owner-campus-1"), ChangeLeadId.of("change-lead"),
                actionId, ActionKey.of("CHG-202607-0001-ACT-01"), Title.of("Action"), List.of(TeamLeadId.of("team-lead")),
                Instant.parse("2026-07-02T00:00:00Z"));

        ActionCompletedIntegrationEvent event =
                new ActionCompletedIntegrationEventMapper().map(domainEvent);

        assertThat(event.changeId()).isEqualTo(changeId);
        assertThat(event.actionId()).isEqualTo(actionId);
        assertThat(event.actionKey()).isEqualTo("CHG-202607-0001-ACT-01");
        assertThat(event.changeLeadId()).isEqualTo("change-lead");
        assertThat(event.teamLeadIds()).containsExactly("team-lead");
        assertThat(event.recipientRoles()).containsExactly("CHANGE_MANAGER");
        assertThat(event.clientCampusId()).isEqualTo("campus-1");
        assertThat(event.ownerCampusId()).isEqualTo("owner-campus-1");
    }
}
