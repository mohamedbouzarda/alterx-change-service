package org.dxc.changeservice.change.features.queries.get_action_by_id.adapter.in.web;

import org.dxc.changeservice.change.features.queries.get_action_by_id.application.GetActionByIdQuery;
import org.dxc.changeservice.change.features.queries.get_action_by_id.application.port.in.IGetActionByIdHandler;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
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

@DisplayName("GetActionByIdController web adapter")
@WebMvcTest(GetActionByIdController.class)
class GetActionByIdControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetActionByIdHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authenticated_user_when_action_is_requested_by_id_then_query_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();

        mockMvc.perform(get("/api/v1/changes/{changeId}/actions/{actionId}", changeId, actionId)
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetActionByIdQuery> captor = ArgumentCaptor.forClass(GetActionByIdQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().actionId()).isEqualTo(actionId);
    }
}
