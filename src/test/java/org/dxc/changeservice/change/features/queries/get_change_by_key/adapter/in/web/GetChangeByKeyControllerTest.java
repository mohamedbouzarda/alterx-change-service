package org.dxc.changeservice.change.features.queries.get_change_by_key.adapter.in.web;

import org.dxc.changeservice.change.features.queries.get_change_by_key.application.GetChangeByKeyQuery;
import org.dxc.changeservice.change.features.queries.get_change_by_key.application.port.in.IGetChangeByKeyHandler;
import org.dxc.changeservice.change.features.queries.shared.application.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.UUID;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangeByKeyController web adapter")
@WebMvcTest(GetChangeByKeyController.class)
class GetChangeByKeyControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeByKeyHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_authenticated_user_when_change_is_requested_by_key_then_query_is_forwarded() throws Exception {
        when(handler.handle(new GetChangeByKeyQuery("CHG-202604-0001"))).thenReturn(change());

        mockMvc.perform(get("/api/v1/changes/by-key/{key}", "CHG-202604-0001")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangeByKeyQuery> captor = ArgumentCaptor.forClass(GetChangeByKeyQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().key()).isEqualTo("CHG-202604-0001");
    }

    private ChangeDetailResponse change() {
        return new ChangeDetailResponse(
                UUID.randomUUID(), "CHG-202604-0001", "Title", "Description", "campus-1", "owner-campus-1", "DRAFT",
                "POSSIBLE", "MAJOR", 4, "MEDIUM", "change-lead-1", Instant.now(), 0, 0
        );
    }
}
