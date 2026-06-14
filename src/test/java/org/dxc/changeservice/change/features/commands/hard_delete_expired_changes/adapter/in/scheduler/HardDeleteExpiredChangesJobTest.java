package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.adapter.in.scheduler;

import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.HardDeleteExpiredChangesCommand;
import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.in.IHardDeleteExpiredChangesHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("HardDeleteExpiredChangesJob scheduler adapter")
class HardDeleteExpiredChangesJobTest {

    @Test
    void given_retention_days_when_job_runs_then_handler_receives_hard_delete_command() {
        IHardDeleteExpiredChangesHandler handler = mock(IHardDeleteExpiredChangesHandler.class);
        HardDeleteExpiredChangesJob job = new HardDeleteExpiredChangesJob(handler, 45);

        job.hardDeleteExpiredChanges();

        ArgumentCaptor<HardDeleteExpiredChangesCommand> captor =
                ArgumentCaptor.forClass(HardDeleteExpiredChangesCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().retentionDays()).isEqualTo(45);
    }
}
