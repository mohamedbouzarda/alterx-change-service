package org.dxc.changeservice.change.features.queries.get_change_by_id.adapter.in.web;

import org.dxc.changeservice.change.features.queries.get_change_by_id.application.GetChangeByIdQuery;
import org.dxc.changeservice.change.features.queries.get_change_by_id.application.port.in.IGetChangeByIdHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangeByIdController web adapter")
@WebMvcTest(GetChangeByIdController.class)
class GetChangeByIdControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeByIdHandler handler;

    @Test
    void given_authenticated_user_when_change_is_requested_by_id_then_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangeByIdQuery> captor = ArgumentCaptor.forClass(GetChangeByIdQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
    }
}
