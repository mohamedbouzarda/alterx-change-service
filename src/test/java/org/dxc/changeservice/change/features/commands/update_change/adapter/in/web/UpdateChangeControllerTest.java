package org.dxc.changeservice.change.features.commands.update_change.adapter.in.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.features.commands.update_change.application.UpdateChangeCommand;
import org.dxc.changeservice.change.features.commands.update_change.application.port.in.IUpdateChangeHandler;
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
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("UpdateChangeController web adapter")
@WebMvcTest(UpdateChangeController.class)
class UpdateChangeControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private IUpdateChangeHandler handler;

    @Test
    void given_authenticated_change_lead_and_put_request_when_change_is_replaced_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsBytes(new UpdateChangeRequest(
                                "ERP rollout",
                                "Replace billing module",
                                "campus-2",
                                Probability.POSSIBLE,
                                ImpactLevel.MAJOR))))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UpdateChangeCommand> captor = ArgumentCaptor.forClass(UpdateChangeCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("ERP rollout");
        assertThat(captor.getValue().probability()).isEqualTo(Probability.POSSIBLE);
        assertThat(captor.getValue().impactLevel()).isEqualTo(ImpactLevel.MAJOR);
    }

    @Test
    void given_authenticated_change_lead_and_patch_params_when_change_is_partially_updated_then_command_is_forwarded() throws Exception {
        UUID changeId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("change-lead-1", "CHANGE_LEAD"))
                        .param("title", "ERP rollout"))
                .andExpect(status().isNoContent());

        ArgumentCaptor<UpdateChangeCommand> captor = ArgumentCaptor.forClass(UpdateChangeCommand.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
        assertThat(captor.getValue().changeLeadId()).isEqualTo("change-lead-1");
        assertThat(captor.getValue().title()).isEqualTo("ERP rollout");
        assertThat(captor.getValue().description()).isNull();
        assertThat(captor.getValue().probability()).isNull();
        assertThat(captor.getValue().impactLevel()).isNull();
    }
}
