package org.dxc.changeservice.change.features.queries.filter_deleted_changes.application;

import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.dtos.DeletedChangeSummaryResponse;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.port.out.IFilterDeletedChanges;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("FilterDeletedChangesHandler")
class FilterDeletedChangesHandlerTest {

    @Test
    void given_deleted_change_query_when_handled_then_returns_the_port_page() {
        IFilterDeletedChanges port = mock(IFilterDeletedChanges.class);
        FilterDeletedChangesHandler handler = new FilterDeletedChangesHandler(port);
        DeletedChangeFilter filter = new DeletedChangeFilter(null, null, null, null, null, null,
                null, null, null, null, null, null, null, null, null);
        PageQuery page = PageQuery.of(0, 20);
        DeletedChangeSummaryResponse item = new DeletedChangeSummaryResponse(
                UUID.randomUUID(), "CHG-202609-0001", "Deleted rollout", "client-campus", "owner-campus",
                "DRAFT", "LOW", 1, null, null, 0, 0);
        when(port.filter(filter, "lead-1", page))
                .thenReturn(new PageResult<>(List.of(item), 0, 20, 1, List.of()));

        var response = handler.handle(new FilterDeletedChangesQuery(filter, page, "lead-1"));

        assertThat(response.content()).containsExactly(item);
        assertThat(response.totalElements()).isEqualTo(1);
        verify(port).filter(filter, "lead-1", page);
    }
}
