package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeJpaUpdater JPA graph updates")
class ChangeJpaUpdaterTest {

    @Test
    void given_existing_jpa_entity_when_update_from_domain_then_scalars_and_collections_are_synchronized() {
        Action existingAction = FeatureTestFixtures.action("Existing action");
        Change domain = FeatureTestFixtures.draftChange();
        domain.addActions(existingAction);
        Attachment attachment = FeatureTestFixtures.attachment("release-plan", "changes/release-plan.pdf");
        domain.addAttachments(attachment);

        ChangeJpaEntity existingJpa = ChangeJpaEntity.builder()
                .id(domain.getId())
                .changeKey("OLD")
                .title("Old title")
                .description("Old description")
                .changeClientCampusId("old-campus")
                .status(ChangeStatus.DRAFT)
                .probability(Probability.IMPROBABLE)
                .impactLevel(ImpactLevel.MINOR)
                .riskScore(2)
                .changeLeadId(FeatureTestFixtures.CHANGE_LEAD_ID)
                .actions(new HashSet<>())
                .attachments(new HashSet<>())
                .build();

        ChangeJpaUpdater.updateJpaEntity(domain, existingJpa);

        assertThat(existingJpa.getChangeKey()).isEqualTo("OLD");
        assertThat(existingJpa.getTitle()).isEqualTo(domain.getTitle().value());
        assertThat(existingJpa.getChangeClientCampusId())
                .isEqualTo(domain.getChangeClientCampusId().value());
        assertThat(existingJpa.getActions()).singleElement().extracting(ActionJpaEntity::getId).isEqualTo(existingAction.getId());
        assertThat(existingJpa.getAttachments()).singleElement().extracting(AttachmentJpaEntity::getId).isEqualTo(attachment.getId());
    }
}
