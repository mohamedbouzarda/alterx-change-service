package org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application;

import org.dxc.changeservice.change.features.commands.hard_delete_expired_changes.application.port.out.IHardDeleteExpiredChanges;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Hard-delete expired changes feature")
@ExtendWith(MockitoExtension.class)
class HardDeleteExpiredChangesHandlerTest {

    @Mock
    private IHardDeleteExpiredChanges hardDeleteExpiredChanges;

    @InjectMocks
    private HardDeleteExpiredChangesHandler handler;

    @Test
    void given_retention_days_when_handler_runs_then_repository_hard_delete_is_called() {
        when(hardDeleteExpiredChanges.hardDelete(30)).thenReturn(3);

        handler.handle(new HardDeleteExpiredChangesCommand(30));

        verify(hardDeleteExpiredChanges).hardDelete(30);
    }
}
