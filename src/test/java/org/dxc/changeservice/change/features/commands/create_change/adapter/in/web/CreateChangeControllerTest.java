package org.dxc.changeservice.change.features.commands.create_change.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeCommand;
import org.dxc.changeservice.change.features.commands.create_change.application.CreateChangeResult;
import org.dxc.changeservice.change.features.commands.create_change.application.port.in.ICreateChangeHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("CreateChangeController web adapter")
@WebMvcTest(CreateChangeController.class)
class CreateChangeControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ICreateChangeHandler handler;

    @Test
    void given_authenticated_change_lead_and_request_when_change_is_created_then_created_response_contains_change_id() throws Exception {
        UUID changeId = UUID.randomUUID();
        when(handler.handle(any(CreateChangeCommand.class)))
                .thenReturn(new CreateChangeResult(changeId, "CHG-202609-0001"));

        mockMvc.perform(post("/api/v1/changes")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChangeRequest(
                                "Replace payment gateway",
                                "Switch payment gateway with controlled rollout.",
                                "campus-1",
                                Probability.POSSIBLE,
                                ImpactLevel.MAJOR
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.changeId").value(changeId.toString()))
                .andExpect(jsonPath("$.changeKey").value("CHG-202609-0001"));

        ArgumentCaptor<CreateChangeCommand> captor = ArgumentCaptor.forClass(CreateChangeCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("Replace payment gateway");
        assertThat(captor.getValue().probability()).isEqualTo(Probability.POSSIBLE);
        assertThat(captor.getValue().impactLevel()).isEqualTo(ImpactLevel.MAJOR);
    }

    @Test
    void given_invalid_request_when_change_is_created_then_validation_error_is_returned() throws Exception {
        mockMvc.perform(post("/api/v1/changes")
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChangeRequest(
                                "",
                                "Switch payment gateway with controlled rollout.",
                                "campus-1",
                                Probability.POSSIBLE,
                                ImpactLevel.MAJOR
                        ))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("REQUEST_VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[?(@.field == 'title')]").exists());

        verify(handler, never()).handle(any(CreateChangeCommand.class));
    }

    @Test
    void given_missing_token_when_change_is_created_then_unauthorized_error_is_returned() throws Exception {
        mockMvc.perform(post("/api/v1/changes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChangeRequest(
                                "Replace payment gateway",
                                "Switch payment gateway with controlled rollout.",
                                "campus-1",
                                Probability.POSSIBLE,
                                ImpactLevel.MAJOR
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("AUTH_TOKEN_MISSING"));

        verify(handler, never()).handle(any(CreateChangeCommand.class));
    }

    @Test
    void given_authenticated_user_without_change_lead_role_when_change_is_created_then_forbidden_error_is_returned() throws Exception {
        mockMvc.perform(post("/api/v1/changes")
                        .with(jwtWithRole("team-lead-1", "TEAM_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateChangeRequest(
                                "Replace payment gateway",
                                "Switch payment gateway with controlled rollout.",
                                "campus-1",
                                Probability.POSSIBLE,
                                ImpactLevel.MAJOR
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("AUTH_ACCESS_DENIED"));

        verify(handler, never()).handle(any(CreateChangeCommand.class));
    }
}
