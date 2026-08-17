package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.HashSet;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeDomainReconstitutor domain graph reconstitution")
class ChangeDomainReconstitutorTest {

    @Test
    void given_change_jpa_graph_when_mapped_to_domain_then_domain_is_reconstituted_without_events() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID replacementAssignmentId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-05-25T08:00:00Z");
        Instant assignedAt = Instant.parse("2026-05-25T08:30:00Z");
        Instant reviewedAt = Instant.parse("2026-05-25T09:00:00Z");

        ChangeJpaEntity changeJpa = ChangeJpaEntity.builder()
                .id(changeId)
                .changeKey("CHG-202605-0001")
                .title("Persisted change")
                .description("Persisted description")
                .clientCampusId("campus-1")
                .ownerCampusId("owner-campus-1")
                .status(ChangeStatus.TEAM_REVIEW)
                .probability(Probability.POSSIBLE)
                .impactLevel(ImpactLevel.MAJOR)
                .riskScore(12)
                .changeLeadId(FeatureTestFixtures.CHANGE_LEAD_ID)
                .createdAt(createdAt)
                .actions(new HashSet<>())
                .attachments(new HashSet<>())
                .build();
        ActionJpaEntity actionJpa = ActionJpaEntity.builder()
                .id(actionId)
                .change(changeJpa)
                .title("Persisted action")
                .description("Action description")
                .rollbackPlan("Rollback")
                .status(ActionStatus.READY_FOR_EXECUTION)
                .createdAt(createdAt)
                .reviewAssignments(new HashSet<>())
                .build();
        ReviewAssignmentJpaEntity assignmentJpa = ReviewAssignmentJpaEntity.builder()
                .id(assignmentId)
                .action(actionJpa)
                .teamLeadId(FeatureTestFixtures.TEAM_LEAD_ID)
                .assignedAt(assignedAt)
                .reviewDecision(ReviewDecision.REJECTED)
                .reviewedAt(reviewedAt)
                .justification("Rejected")
                .build();
        ReviewAssignmentJpaEntity replacementAssignmentJpa = ReviewAssignmentJpaEntity.builder()
                .id(replacementAssignmentId)
                .action(actionJpa)
                .teamLeadId("team-lead-replacement")
                .assignedAt(assignedAt.plusSeconds(60))
                .previousAssignmentId(assignmentId)
                .reviewDecision(ReviewDecision.APPROVED)
                .reviewedAt(reviewedAt.plusSeconds(60))
                .justification("Approved replacement")
                .build();
        AttachmentJpaEntity attachmentJpa = AttachmentJpaEntity.builder()
                .id(attachmentId)
                .change(changeJpa)
                .name("release-plan")
                .extension("pdf")
                .storagePath("changes/release-plan.pdf")
                .build();
        actionJpa.getReviewAssignments().add(assignmentJpa);
        actionJpa.getReviewAssignments().add(replacementAssignmentJpa);
        changeJpa.getActions().add(actionJpa);
        changeJpa.getAttachments().add(attachmentJpa);

        Change domain = ChangeDomainReconstitutor.toDomain(changeJpa);

        assertThat(domain.getId()).isEqualTo(changeId);
        assertThat(domain.getStatus()).isEqualTo(ChangeStatus.TEAM_REVIEW);
        assertThat(domain.getActions()).singleElement().satisfies(action -> {
            assertThat(action.getId()).isEqualTo(actionId);
            assertThat(action.getTeamLeadAssignments()).hasSize(2);
            assertThat(action.getTeamLeadAssignments())
                    .filteredOn(assignment -> assignment.getId().equals(assignmentId))
                    .singleElement()
                    .satisfies(assignment -> assertThat(assignment.getPreviousAssignmentId()).isNull());
            assertThat(action.getTeamLeadAssignments())
                    .filteredOn(assignment -> assignment.getId().equals(replacementAssignmentId))
                    .singleElement()
                    .satisfies(assignment -> {
                        assertThat(assignment.getPreviousAssignmentId().value()).isEqualTo(assignmentId);
                        assertThat(assignment.getDecisionStatus()).isEqualTo(ReviewDecision.APPROVED);
                    });
        });
        assertThat(domain.getAttachments()).singleElement().satisfies(attachment ->
                assertThat(attachment.getFilename()).isEqualTo("release-plan.pdf"));
        assertThat(domain.pullDomainEvents()).isEmpty();
    }
}
