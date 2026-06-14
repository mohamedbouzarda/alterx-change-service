package org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.adapter.in.scheduler;

import org.dxc.changeservice.change.features.commands.auto_reject_assignment_timeout.application.port.in.IAutoRejectAssignmentTimeoutHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("AutoRejectAssignmentTimeoutJob scheduler adapter")
class AutoRejectAssignmentTimeoutJobTest {

    @Test
    void given_job_runs_when_assignments_are_rejected_then_handler_is_called() {
        IAutoRejectAssignmentTimeoutHandler handler = mock(IAutoRejectAssignmentTimeoutHandler.class);
        AutoRejectAssignmentTimeoutJob job = new AutoRejectAssignmentTimeoutJob(handler);

        job.rejectExpiredAssignments();

        verify(handler).handle(null);
    }
}
