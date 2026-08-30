package org.dxc.changeservice.change.adapter.in.web;

import jakarta.annotation.security.RolesAllowed;
import org.dxc.changeservice.change.features.commands.add_action.adapter.in.web.AddActionController;
import org.dxc.changeservice.change.features.commands.add_actions.adapter.in.web.AddActionsController;
import org.dxc.changeservice.change.features.commands.add_attachment.adapter.in.web.AddAttachmentController;
import org.dxc.changeservice.change.features.commands.add_attachments.adapter.in.web.AddAttachmentsController;
import org.dxc.changeservice.change.features.commands.assign_team_lead.adapter.in.web.AssignTeamLeadController;
import org.dxc.changeservice.change.features.commands.cancel_change.adapter.in.web.CancelChangeController;
import org.dxc.changeservice.change.features.commands.complete_change.adapter.in.web.CompleteChangeController;
import org.dxc.changeservice.change.features.commands.create_change.adapter.in.web.CreateChangeController;
import org.dxc.changeservice.change.features.commands.delete_change.adapter.in.web.DeleteChangeController;
import org.dxc.changeservice.change.features.commands.mark_action_as_done.adapter.in.web.MarkActionAsDoneController;
import org.dxc.changeservice.change.features.commands.remind_pending_team_leads.adapter.in.web.RemindPendingTeamLeadsController;
import org.dxc.changeservice.change.features.commands.record_team_lead_decision.adapter.in.web.RecordTeamLeadDecisionController;
import org.dxc.changeservice.change.features.commands.remove_action.adapter.in.web.RemoveActionController;
import org.dxc.changeservice.change.features.commands.remove_attachment.adapter.in.web.RemoveAttachmentController;
import org.dxc.changeservice.change.features.commands.restore_change.adapter.in.web.RestoreChangeController;
import org.dxc.changeservice.change.features.commands.start_team_review.adapter.in.web.StartTeamReviewController;
import org.dxc.changeservice.change.features.commands.submit_to_outsourcing_manager.adapter.in.web.SubmitToOutsourcingManagerController;
import org.dxc.changeservice.change.features.commands.update_action.adapter.in.web.UpdateActionController;
import org.dxc.changeservice.change.features.commands.update_change.adapter.in.web.UpdateChangeController;
import org.dxc.changeservice.change.features.queries.filter_actions.adapter.in.web.FilterActionsController;
import org.dxc.changeservice.change.features.queries.filter_changes.adapter.in.web.FilterChangesController;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.adapter.in.web.FilterReviewAssignmentsController;
import org.dxc.changeservice.change.features.queries.check_change_existence.adapter.in.web.ChangeExistenceController;
import org.dxc.changeservice.change.features.queries.get_action_by_id.adapter.in.web.GetActionByIdController;
import org.dxc.changeservice.change.features.queries.get_change_attachments.adapter.in.web.GetChangeAttachmentsController;
import org.dxc.changeservice.change.features.queries.get_change_by_id.adapter.in.web.GetChangeByIdController;
import org.dxc.changeservice.change.features.queries.get_change_by_key.adapter.in.web.GetChangeByKeyController;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.adapter.in.web.GetChangeIdsByClientCampusController;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.adapter.in.web.GetChangeIdsByOwnerCampusController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Change web adapter security contracts")
class ChangeControllerSecurityContractTest {

    private static final Set<String> VALID_ROLES = Set.of(
            "CHANGE_LEAD",
            "TEAM_LEAD",
            "OUTSOURCING_MANAGER",
            "CHANGE_MANAGER",
            "INCIDENT_MANAGER",
            "CHANGE_SERVICE_INTERNAL_CALLER"
    );

    private static final Map<Class<?>, Set<String>> EXPECTED_ROLES_BY_CONTROLLER = Map.ofEntries(
            Map.entry(AddActionController.class, Set.of("CHANGE_LEAD")),
            Map.entry(AddActionsController.class, Set.of("CHANGE_LEAD")),
            Map.entry(AddAttachmentController.class, Set.of("CHANGE_LEAD")),
            Map.entry(AddAttachmentsController.class, Set.of("CHANGE_LEAD")),
            Map.entry(AssignTeamLeadController.class, Set.of("CHANGE_LEAD")),
            Map.entry(CancelChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(CompleteChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(CreateChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(DeleteChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(MarkActionAsDoneController.class, Set.of("TEAM_LEAD")),
            Map.entry(RemindPendingTeamLeadsController.class, Set.of("CHANGE_LEAD")),
            Map.entry(RecordTeamLeadDecisionController.class, Set.of("TEAM_LEAD")),
            Map.entry(RemoveActionController.class, Set.of("CHANGE_LEAD")),
            Map.entry(RemoveAttachmentController.class, Set.of("CHANGE_LEAD")),
            Map.entry(RestoreChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(StartTeamReviewController.class, Set.of("CHANGE_LEAD")),
            Map.entry(SubmitToOutsourcingManagerController.class, Set.of("CHANGE_LEAD")),
            Map.entry(UpdateActionController.class, Set.of("CHANGE_LEAD")),
            Map.entry(UpdateChangeController.class, Set.of("CHANGE_LEAD")),
            Map.entry(FilterActionsController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(FilterChangesController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(FilterReviewAssignmentsController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetChangeByIdController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "CHANGE_MANAGER", "OUTSOURCING_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetChangeByKeyController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "OUTSOURCING_MANAGER", "CHANGE_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetChangeAttachmentsController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "OUTSOURCING_MANAGER", "CHANGE_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetActionByIdController.class, Set.of("CHANGE_LEAD", "TEAM_LEAD", "OUTSOURCING_MANAGER", "CHANGE_MANAGER", "CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(ChangeExistenceController.class, Set.of("CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetChangeIdsByClientCampusController.class, Set.of("CHANGE_SERVICE_INTERNAL_CALLER")),
            Map.entry(GetChangeIdsByOwnerCampusController.class, Set.of("CHANGE_SERVICE_INTERNAL_CALLER"))
    );

    @Test
    void given_change_rest_controllers_when_security_contract_is_checked_then_each_controller_has_expected_roles() {
        assertThat(EXPECTED_ROLES_BY_CONTROLLER).hasSize(29);

        EXPECTED_ROLES_BY_CONTROLLER.forEach((controller, expectedRoles) -> {
            assertThat(controller.getAnnotation(RestController.class))
                    .as("%s must be a REST controller", controller.getSimpleName())
                    .isNotNull();

            RolesAllowed rolesAllowed = controller.getAnnotation(RolesAllowed.class);
            assertThat(rolesAllowed)
                    .as("%s must declare @RolesAllowed", controller.getSimpleName())
                    .isNotNull();

            assertThat(Set.of(rolesAllowed.value()))
                    .as("%s roles", controller.getSimpleName())
                    .isEqualTo(expectedRoles);
        });
    }

    @Test
    void given_change_rest_controllers_when_roles_are_checked_then_only_known_business_roles_are_used() {
        List<String> invalidRoles = EXPECTED_ROLES_BY_CONTROLLER.keySet().stream()
                .flatMap(controller -> Set.of(controller.getAnnotation(RolesAllowed.class).value()).stream())
                .filter(role -> !VALID_ROLES.contains(role))
                .toList();

        assertThat(invalidRoles).isEmpty();
    }
}
