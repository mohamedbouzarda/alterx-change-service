package org.dxc.changeservice.change.features.queries.get_change_by_key.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.change.features.queries.common.ports.out.IUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.Mockito.when;

@DisplayName("Get change by key feature")
@ExtendWith(MockitoExtension.class)
class GetChangeByKeyHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IUserService userService;

    @InjectMocks
    private GetChangeByKeyHandler handler;

    @Test
    void given_existing_change_key_when_get_by_key_then_detail_response_is_returned() {
        Change change = draftChange();
        when(changeRepository.findByKey(ChangeKey.of("CHG-202605-0001"))).thenReturn(Optional.of(change));
        when(userService.findUserById(change.getChangeLeadId().value())).thenReturn(Optional.empty());

        ChangeDetailResponse response = handler.handle(new GetChangeByKeyQuery("CHG-202605-0001"));

        assertThat(response.id()).isEqualTo(change.getId());
        assertThat(response.key()).isEqualTo("CHG-202605-0001");
        assertThat(response.changeLeadFirstName()).isNull();
    }

    @Test
    void given_missing_change_key_when_get_by_key_then_resource_not_found_is_thrown() {
        when(changeRepository.findByKey(ChangeKey.of("CHG-202605-9999"))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new GetChangeByKeyQuery("CHG-202605-9999")))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
