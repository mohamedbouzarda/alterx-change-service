package org.dxc.changeservice.change.features.queries.get_change_suggestions.adapter.in.web;

import org.dxc.changeservice.change.adapter.in.web.security.ChangeReadAccessAuthorizer;
import org.dxc.changeservice.change.features.queries.filter_changes.application.ChangeReadScope;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.GetChangeSuggestionsQuery;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.dtos.ChangeSuggestionResponse;
import org.dxc.changeservice.change.features.queries.get_change_suggestions.application.port.in.IGetChangeSuggestionsHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangeSuggestionsController web adapter")
@WebMvcTest(GetChangeSuggestionsController.class)
class GetChangeSuggestionsControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangeSuggestionsHandler handler;

    @MockitoBean
    private ChangeReadAccessAuthorizer accessAuthorizer;

    @Test
    void given_valid_q_and_authenticated_change_lead_when_suggestions_queried_then_returns_ok_with_dto_list() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(accessAuthorizer.readScope(any(), any())).thenReturn(ChangeReadScope.fullAccess());
        when(handler.handle(any(GetChangeSuggestionsQuery.class))).thenReturn(List.of(
                new ChangeSuggestionResponse(changeId, "CHG-202609-0018", "Network maintenance")
        ));

        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "  network  ")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(changeId.toString()))
                .andExpect(jsonPath("$[0].key").value("CHG-202609-0018"))
                .andExpect(jsonPath("$[0].title").value("Network maintenance"));

        ArgumentCaptor<GetChangeSuggestionsQuery> captor = ArgumentCaptor.forClass(GetChangeSuggestionsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().text()).isEqualTo("network");
        assertThat(captor.getValue().limit()).isEqualTo(5);
        assertThat(captor.getValue().readScope()).isEqualTo(ChangeReadScope.fullAccess());
    }

    @Test
    void given_custom_limit_when_suggestions_queried_then_custom_limit_is_passed() throws Exception {
        when(accessAuthorizer.readScope(any(), any())).thenReturn(ChangeReadScope.fullAccess());
        when(handler.handle(any(GetChangeSuggestionsQuery.class))).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "CHG")
                        .param("limit", "10")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangeSuggestionsQuery> captor = ArgumentCaptor.forClass(GetChangeSuggestionsQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().limit()).isEqualTo(10);
    }

    @Test
    void given_missing_q_parameter_when_suggestions_queried_then_returns_bad_request() throws Exception {
        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_blank_or_short_q_parameter_when_suggestions_queried_then_returns_bad_request() throws Exception {
        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "   ")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "a")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", " a ")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_limit_out_of_range_when_suggestions_queried_then_returns_bad_request() throws Exception {
        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "network")
                        .param("limit", "0")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "network")
                        .param("limit", "11")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void given_unauthenticated_request_when_suggestions_queried_then_returns_unauthorized() throws Exception {
        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "network"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void given_unauthorized_role_when_suggestions_queried_then_returns_forbidden() throws Exception {
        mockMvc.perform(get("/api/v1/changes/suggestions")
                        .param("q", "network")
                        .with(jwtWithRole("user-1", "EMPLOYEE")))
                .andExpect(status().isForbidden());
    }
}
