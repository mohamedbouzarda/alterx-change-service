package org.dxc.changeservice.change.features.queries.get_change_by_id.application;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.repository.IChangeRepository;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.change.features.queries.common.ports.out.IUserService;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.CHANGE_LEAD_ID;
import static org.dxc.changeservice.change.features.FeatureTestFixtures.draftChange;
import static org.mockito.Mockito.when;

@DisplayName("Get change by id feature")
@ExtendWith(MockitoExtension.class)
class GetChangeByIdHandlerTest {

    @Mock
    private IChangeRepository changeRepository;

    @Mock
    private IUserService userService;

    @InjectMocks
    private GetChangeByIdHandler handler;

    @Test
    void given_existing_change_when_get_by_id_then_detail_response_is_returned_with_user_names() {
        Change change = draftChange();
        when(changeRepository.findById(change.getId())).thenReturn(Optional.of(change));
        when(userService.findUserById(CHANGE_LEAD_ID)).thenReturn(Optional.of(new UserResponse(
                CHANGE_LEAD_ID, "Yassin", "Saaden", "yassin.saaden@example.com")));

        ChangeDetailResponse response = handler.handle(new GetChangeByIdQuery(change.getId()));

        assertThat(response.id()).isEqualTo(change.getId());
        assertThat(response.changeLeadFirstName()).isEqualTo("Yassin");
        assertThat(response.changeLeadLastName()).isEqualTo("Saaden");
    }

    @Test
    void given_missing_change_when_get_by_id_then_resource_not_found_is_thrown() {
        UUID changeId = UUID.randomUUID();
        when(changeRepository.findById(changeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> handler.handle(new GetChangeByIdQuery(changeId)))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
