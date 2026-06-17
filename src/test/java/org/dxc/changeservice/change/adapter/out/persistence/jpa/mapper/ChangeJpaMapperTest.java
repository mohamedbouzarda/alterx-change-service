package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeJpaMapper JPA graph creation")
class ChangeJpaMapperTest {

    @Test
    void given_change_domain_graph_when_mapped_to_jpa_then_scalar_fields_and_children_are_copied() {
        Action action = FeatureTestFixtures.action("Persist action");
        Attachment attachment = FeatureTestFixtures.attachment("release-plan", "changes/release-plan.pdf");
        Change change = FeatureTestFixtures.teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TeamLeadId.of(FeatureTestFixtures.TEAM_LEAD_ID));
        change.recordTeamLeadDecisionOnAction(
                action.getId(),
                TeamLeadId.of(FeatureTestFixtures.TEAM_LEAD_ID),
                ReviewDecision.APPROVED,
                "Approved");
        change.restore(ChangeLeadId.of(FeatureTestFixtures.CHANGE_LEAD_ID));
        change.addAttachments(attachment);

        ChangeJpaEntity jpa = ChangeJpaMapper.toJpa(change);

        assertThat(jpa.getId()).isEqualTo(change.getId());
        assertThat(jpa.getChangeKey()).isEqualTo(change.getKey().value());
        assertThat(jpa.getRiskScore()).isEqualTo(change.getRiskAssessment().score());
        assertThat(jpa.getActions()).singleElement().satisfies(actionJpa -> {
            assertThat(actionJpa.getId()).isEqualTo(action.getId());
            assertThat(actionJpa.getChange()).isSameAs(jpa);
            assertThat(actionJpa.getReviewAssignments()).singleElement().satisfies(assignmentJpa ->
                    assertThat(assignmentJpa.getReviewDecision()).isEqualTo(ReviewDecision.APPROVED));
        });
        assertThat(jpa.getAttachments()).singleElement().satisfies(attachmentJpa -> {
            assertThat(attachmentJpa.getId()).isEqualTo(attachment.getId());
            assertThat(attachmentJpa.getChange()).isSameAs(jpa);
            assertThat(attachmentJpa.getStoragePath()).isEqualTo("changes/release-plan.pdf");
        });
    }
}
