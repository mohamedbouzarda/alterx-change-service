package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.out.IGetChangeIdsByClientCampus;
import org.dxc.changeservice.seedwork.query.dtos.PageResponse;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("Get change IDs by client campus feature")
@ExtendWith(MockitoExtension.class)
class GetChangeIdsByClientCampusHandlerTest {

    @Mock
    private IGetChangeIdsByClientCampus readModel;

    @InjectMocks
    private GetChangeIdsByClientCampusHandler handler;

    @Test
    void given_client_campus_when_change_ids_are_requested_then_active_ids_are_returned_with_page_metadata() {
        PageQuery pageQuery = PageQuery.of(0, 100);
        UUID changeId = UUID.randomUUID();
        when(readModel.findActiveIdsByClientCampusId(CampusId.of("campus-1"), pageQuery))
                .thenReturn(new PageResult<>(List.of(changeId), 0, 100, 1, List.of()));

        PageResponse<UUID> response = handler.handle(
                new GetChangeIdsByClientCampusQuery(" campus-1 ", pageQuery));

        assertThat(response.content()).containsExactly(changeId);
        assertThat(response.totalElements()).isEqualTo(1);
        verify(readModel).findActiveIdsByClientCampusId(CampusId.of("campus-1"), pageQuery);
    }
}
