package org.dxc.changeservice.change.features.queries.get_changes_dashboard.adapter.in.web;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.GetChangesDashboardQuery;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.dtos.*;
import org.dxc.changeservice.change.features.queries.get_changes_dashboard.application.port.in.IGetChangesDashboardHandler;
import org.dxc.changeservice.testsupport.WebAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("GetChangesDashboardController web adapter")
@WebMvcTest(GetChangesDashboardController.class)
class GetChangesDashboardControllerTest extends WebAdapterTestSupport {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IGetChangesDashboardHandler handler;

    @Test
    void given_change_lead_when_dashboard_requested_then_returns_200_and_exact_json_shape() throws Exception {
        ChangesDashboardResponse sampleResponse = createSampleResponse();
        when(handler.handle(any(GetChangesDashboardQuery.class))).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/changes/dashboard")
                        .with(jwtWithRole("lead-123", "CHANGE_LEAD")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalChanges").value(10))
                .andExpect(jsonPath("$.activeChanges").value(8))
                .andExpect(jsonPath("$.atRiskActiveChanges").value(3))
                .andExpect(jsonPath("$.averageActiveRiskScore").value(7.5))
                .andExpect(jsonPath("$.changesByStatus").isArray())
                .andExpect(jsonPath("$.changesByStatus[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.changesByStatus[0].count").value(3))
                .andExpect(jsonPath("$.changesByStatus[0].byRisk[0].riskLevel").value("LOW"))
                .andExpect(jsonPath("$.changesByStatus[0].byRisk[0].count").value(3))
                .andExpect(jsonPath("$.changesByRiskLevel").isArray())
                .andExpect(jsonPath("$.changesByRiskLevel[0].riskLevel").value("LOW"))
                .andExpect(jsonPath("$.actionsByStatus").isArray())
                .andExpect(jsonPath("$.actionsByStatus[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.workflow.changesWithPendingTeamLeadAssignments").value(1))
                .andExpect(jsonPath("$.workflow.pendingTeamLeadAssignments").value(2))
                .andExpect(jsonPath("$.workflow.changesReadyForExecution").value(3))
                .andExpect(jsonPath("$.workflow.changesReadyToComplete").value(2))
                .andExpect(jsonPath("$.workflow.actionsDone").doesNotExist())
                .andExpect(jsonPath("$.weeklyCreations[0].weekStart").value("2026-08-10"))
                .andExpect(jsonPath("$.weeklyCreations[0].count").value(2))
                .andExpect(jsonPath("$.recentChanges").isArray())
                .andExpect(jsonPath("$.recentChanges[0].key").value("CHG-202609-0001"))
                .andExpect(jsonPath("$.recentChanges[0].title").value("Example Change"))
                .andExpect(jsonPath("$.recentChanges[0].status").value("DRAFT"))
                .andExpect(jsonPath("$.recentChanges[0].riskLevel").value("LOW"))
                .andExpect(jsonPath("$.recentChanges[0].riskScore").value(2))
                .andExpect(jsonPath("$.recentChanges[0].lastActivityAt").value("2026-09-29T10:00:00Z"))
                .andExpect(jsonPath("$.recentChanges[0].actionCount").value(1))
                .andExpect(jsonPath("$.recentChanges[0].attachmentCount").value(0));

        ArgumentCaptor<GetChangesDashboardQuery> captor = ArgumentCaptor.forClass(GetChangesDashboardQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeLeadId()).isEqualTo("lead-123");
    }

    @Test
    void given_multiple_roles_user_with_change_lead_when_dashboard_requested_then_still_scopes_strictly_to_jwt_subject() throws Exception {
        ChangesDashboardResponse sampleResponse = createSampleResponse();
        when(handler.handle(any(GetChangesDashboardQuery.class))).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/changes/dashboard")
                        .with(jwt()
                                .jwt(j -> j.subject("lead-multi"))
                                .authorities(
                                        new SimpleGrantedAuthority("ROLE_CHANGE_LEAD"),
                                        new SimpleGrantedAuthority("ROLE_TEAM_LEAD"),
                                        new SimpleGrantedAuthority("ROLE_OUTSOURCING_MANAGER")
                                )))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangesDashboardQuery> captor = ArgumentCaptor.forClass(GetChangesDashboardQuery.class);
        verify(handler).handle(captor.capture());
        // Must strictly use jwt.getSubject() without broadening to team-lead or campus-wide scope
        assertThat(captor.getValue().changeLeadId()).isEqualTo("lead-multi");
    }

    @Test
    void given_internal_caller_when_dashboard_requested_then_returns_200() throws Exception {
        ChangesDashboardResponse sampleResponse = createSampleResponse();
        when(handler.handle(any(GetChangesDashboardQuery.class))).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/v1/changes/dashboard")
                        .with(jwtWithRole("internal-service-caller", "CHANGE_SERVICE_INTERNAL_CALLER")))
                .andExpect(status().isOk());

        ArgumentCaptor<GetChangesDashboardQuery> captor = ArgumentCaptor.forClass(GetChangesDashboardQuery.class);
        verify(handler).handle(captor.capture());
        assertThat(captor.getValue().changeLeadId()).isEqualTo("internal-service-caller");
    }

    @Test
    void given_unauthenticated_request_when_dashboard_requested_then_returns_401() throws Exception {
        mockMvc.perform(get("/api/v1/changes/dashboard"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void given_unauthorized_role_when_dashboard_requested_then_returns_403() throws Exception {
        mockMvc.perform(get("/api/v1/changes/dashboard")
                        .with(jwtWithRole("team-lead-only", "TEAM_LEAD")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/changes/dashboard")
                        .with(jwtWithRole("outsourcing-mgr-only", "OUTSOURCING_MANAGER")))
                .andExpect(status().isForbidden());
    }

    private ChangesDashboardResponse createSampleResponse() {
        List<ChangeStatusCountResponse> changesByStatus = new ArrayList<>();
        for (ChangeStatus s : ChangeStatus.values()) {
            changesByStatus.add(new ChangeStatusCountResponse(s.name(), s == ChangeStatus.DRAFT ? 3 : 1, List.of(
                    new ChangeRiskLevelCountResponse("LOW", s == ChangeStatus.DRAFT ? 3 : 1),
                    new ChangeRiskLevelCountResponse("MEDIUM", 0),
                    new ChangeRiskLevelCountResponse("HIGH", 0),
                    new ChangeRiskLevelCountResponse("CRITICAL", 0)
            )));
        }

        List<ChangeRiskLevelCountResponse> changesByRiskLevel = new ArrayList<>();
        for (RiskLevel r : RiskLevel.values()) {
            changesByRiskLevel.add(new ChangeRiskLevelCountResponse(r.name(), 2));
        }

        List<ActionStatusCountResponse> actionsByStatus = new ArrayList<>();
        for (ActionStatus a : ActionStatus.values()) {
            actionsByStatus.add(new ActionStatusCountResponse(a.name(), 1));
        }

        DashboardWorkflowResponse workflow = new DashboardWorkflowResponse(1, 2, 3, 2);

        List<RecentChangeResponse> recentChanges = List.of(
                new RecentChangeResponse(
                        "CHG-202609-0001",
                        "Example Change",
                        "DRAFT",
                        "LOW",
                        2,
                        Instant.parse("2026-09-28T10:00:00Z"),
                        Instant.parse("2026-09-29T10:00:00Z"),
                        1,
                        0
                )
        );

        return new ChangesDashboardResponse(
                10,
                8,
                3,
                7.5,
                changesByStatus,
                changesByRiskLevel,
                actionsByStatus,
                workflow,
                List.of(new WeeklyChangeCreationResponse("2026-08-10", 2)),
                recentChanges
        );
    }
}
