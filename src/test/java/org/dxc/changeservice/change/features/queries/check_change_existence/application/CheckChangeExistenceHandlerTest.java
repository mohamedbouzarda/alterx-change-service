package org.dxc.changeservice.change.features.queries.check_change_existence.application;

import org.dxc.changeservice.change.features.queries.shared.application.ports.out.IChangeExistenceQuery;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("Check Change existence feature")
@ExtendWith(MockitoExtension.class)
class CheckChangeExistenceHandlerTest {

    @Mock
    private IChangeExistenceQuery changeExistenceQuery;

    @InjectMocks
    private CheckChangeExistenceHandler handler;

    @Test
    void given_existing_active_change_when_checked_then_handler_completes() {
        UUID changeId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(true);

        assertThatCode(() -> handler.handle(new CheckChangeExistenceQuery(changeId)))
                .doesNotThrowAnyException();
    }

    @Test
    void given_missing_or_deleted_change_when_checked_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeExistenceQuery.existsById(changeId)).thenReturn(false);

        assertThatThrownBy(() -> handler.handle(new CheckChangeExistenceQuery(changeId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
