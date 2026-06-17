package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.dxc.changeservice.change.features.queries.common.dtos.ChangeDetailResponse;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Change domain to DTO mapper")
class ChangeDomainToDtoTest {

    @Test
    void given_change_with_nested_actions_assignments_and_attachments_when_mapped_then_detail_response_contains_nested_dtos() {
        Action action = FeatureTestFixtures.action("Review action");
        Attachment attachment = FeatureTestFixtures.attachment("release-plan", "changes/release-plan.pdf");
        Change change = FeatureTestFixtures.teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TeamLeadId.of(FeatureTestFixtures.TEAM_LEAD_ID));
        change.recordTeamLeadDecisionOnAction(action.getId(), TeamLeadId.of(FeatureTestFixtures.TEAM_LEAD_ID), ReviewDecision.APPROVED, "Approved");
        change.restore(ChangeLeadId.of(FeatureTestFixtures.CHANGE_LEAD_ID));
        change.addAttachments(attachment);

        ChangeDetailResponse response = ChangeDomainToDto.toDetailResponse(
                change,
                new UserResponse(FeatureTestFixtures.CHANGE_LEAD_ID, "Yassin", "Saaden", "yassin.saaden@example.com"));

        assertThat(response.id()).isEqualTo(change.getId());
        assertThat(response.changeLeadFirstName()).isEqualTo("Yassin");
        assertThat(response.actions()).singleElement().satisfies(actionResponse -> {
            assertThat(actionResponse.id()).isEqualTo(action.getId());
            assertThat(actionResponse.teamLeadAssignments()).singleElement().satisfies(assignment ->
                    assertThat(assignment.decision()).isEqualTo("APPROVED"));
        });
        assertThat(response.attachments()).singleElement().satisfies(attachmentResponse -> {
            assertThat(attachmentResponse.filename()).isEqualTo("release-plan.pdf");
            assertThat(attachmentResponse.extension()).isEqualTo("pdf");
        });
    }

    @Test
    void given_change_without_user_when_mapped_then_user_names_are_null() {
        Change change = FeatureTestFixtures.draftChange();

        ChangeDetailResponse response = ChangeDomainToDto.toDetailResponse(change, null);

        assertThat(response.changeLeadFirstName()).isNull();
        assertThat(response.changeLeadLastName()).isNull();
    }
}
