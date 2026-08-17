package org.dxc.changeservice.change.features.queries.check_change_existence.adapter.in.web;

import org.dxc.changeservice.change.features.queries.check_change_existence.application.CheckChangeExistenceQuery;
import org.dxc.changeservice.change.features.queries.check_change_existence.application.port.in.ICheckChangeExistenceHandler;
import org.dxc.changeservice.seedwork.application.exceptions.ResourceNotFoundException;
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
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("Change existence web adapter")
@WebMvcTest(ChangeExistenceController.class)
class ChangeExistenceControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ICheckChangeExistenceHandler handler;

    @Test
    void given_change_service_internal_caller_and_existing_change_when_checked_then_ok_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        mockMvc.perform(head("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("incident-service", "CHANGE_SERVICE_INTERNAL_CALLER")))
                .andExpect(status().isOk())
                .andExpect(content().string(""));

        ArgumentCaptor<CheckChangeExistenceQuery> captor = ArgumentCaptor.forClass(CheckChangeExistenceQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeId()).isEqualTo(changeId);
    }

    @Test
    void given_change_service_internal_caller_and_missing_change_when_checked_then_not_found_is_returned() throws Exception {
        UUID changeId = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Change", changeId))
                .when(handler).handle(new CheckChangeExistenceQuery(changeId));

        mockMvc.perform(head("/api/v1/changes/{changeId}", changeId)
                        .with(jwtWithRole("incident-service", "CHANGE_SERVICE_INTERNAL_CALLER")))
                .andExpect(status().isNotFound());
    }

    @Test
    void given_end_user_when_checked_then_forbidden_is_returned() throws Exception {
        mockMvc.perform(head("/api/v1/changes/{changeId}", UUID.randomUUID())
                        .with(jwtWithRole("incident-manager-1", "INCIDENT_MANAGER")))
                .andExpect(status().isForbidden());
    }
}
