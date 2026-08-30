package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application;

import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.application.port.out.IGetChangeIdsByOwnerCampus;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.dtos.PageResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@DisplayName("Get change IDs by owner campus feature")
@ExtendWith(MockitoExtension.class)
class GetChangeIdsByOwnerCampusHandlerTest {

    @Mock
    private IGetChangeIdsByOwnerCampus getChangeIdsByOwnerCampus;

    @InjectMocks
    private GetChangeIdsByOwnerCampusHandler handler;

    @Test
    void given_owner_campus_when_change_ids_are_requested_then_active_ids_are_returned_with_page_metadata() {
        PageQuery pageQuery = PageQuery.of(0, 100);
        UUID changeId = UUID.randomUUID();
        when(getChangeIdsByOwnerCampus.findActiveIdsByOwnerCampusId(CampusId.of("campus-1"), pageQuery))
                .thenReturn(new PageResult<>(List.of(changeId), 0, 100, 1, List.of()));

        PageResponse<UUID> response = handler.handle(
                new GetChangeIdsByOwnerCampusQuery(" campus-1 ", pageQuery));

        assertThat(response.content()).containsExactly(changeId);
        assertThat(response.totalElements()).isEqualTo(1);
        verify(getChangeIdsByOwnerCampus).findActiveIdsByOwnerCampusId(CampusId.of("campus-1"), pageQuery);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t", "\n"})
    void given_blank_or_null_owner_campus_when_handled_then_invalid_value_object_exception_is_thrown(String invalidCampusId) {
        PageQuery pageQuery = PageQuery.of(0, 50);

        assertThatThrownBy(() -> handler.handle(new GetChangeIdsByOwnerCampusQuery(invalidCampusId, pageQuery)))
                .isInstanceOf(InvalidValueObjectException.class);

        verifyNoInteractions(getChangeIdsByOwnerCampus);
    }

    @Test
    void given_no_changes_for_owner_campus_when_handled_then_empty_page_response_is_returned() {
        PageQuery pageQuery = PageQuery.of(0, 20);
        when(getChangeIdsByOwnerCampus.findActiveIdsByOwnerCampusId(CampusId.of("campus-empty"), pageQuery))
                .thenReturn(new PageResult<>(List.of(), pageQuery.pageNumber(), pageQuery.pageSize(), 0, List.of()));

        PageResponse<UUID> response = handler.handle(
                new GetChangeIdsByOwnerCampusQuery("campus-empty", pageQuery));

        assertThat(response.content()).isEmpty();
        assertThat(response.totalElements()).isZero();
    }
}
