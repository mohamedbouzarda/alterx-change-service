package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.shared.adapter.out.persistence.jpa.utils.CollectionSynchronizer;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Builds a new JPA entity graph from a Change aggregate for initial inserts.
 */
public final class ChangeJpaMapper {

    private ChangeJpaMapper() {}

    /**
     * Maps the domain model to the JPA representation.
     *
     * @param domain domain model instance
     * @return mapped target representation
     */
    public static ChangeJpaEntity toJpa(Change domain) {
        ChangeJpaEntity changeJpa = ChangeJpaEntity.builder()
                .id(domain.getId())
                .changeKey(domain.getKey().value())
                .title(domain.getTitle().value())
                .description(domain.getDescription().asString())
                .clientCampusId(domain.getClientCampusId().value())
                .ownerCampusId(domain.getOwnerCampusId().value())
                .status(domain.getStatus())
                .probability(domain.getProbability())
                .impactLevel(domain.getImpactLevel())
                .riskScore(domain.getRiskAssessment().score())
                .riskLevel(domain.getRiskAssessment().level())
                .changeLeadId(domain.getChangeLeadId().value())
                .createdAt(domain.getCreatedAt())
                .build();

        Set<ActionJpaEntity> actionJpas = domain.getActions().stream()
                .map(action -> createAction(action, changeJpa))
                .collect(Collectors.toSet());
        changeJpa.setActions(actionJpas);

        Set<AttachmentJpaEntity> attachmentJpas = domain.getAttachments().stream()
                .map(attachment -> createAttachment(attachment, changeJpa))
                .collect(Collectors.toSet());
        changeJpa.setAttachments(attachmentJpas);

        return changeJpa;
    }

    static ActionJpaEntity createAction(Action domainAction, ChangeJpaEntity parentChange) {
        ActionJpaEntity newAction = ActionJpaEntity.builder()
                .id(domainAction.getId())
                .actionKey(domainAction.getKey() != null ? domainAction.getKey().value() : null)
                .change(parentChange)
                .title(domainAction.getTitle().value())
                .description(domainAction.getDescription().value().orElse(null))
                .rollbackPlan(domainAction.getRollbackPlan().value().orElse(null))
                .status(domainAction.getStatus())
                .createdAt(domainAction.getCreatedAt())
                .build();

        CollectionSynchronizer.synchronize(
                newAction.getReviewAssignments(),
                domainAction.getTeamLeadAssignments(),
                ReviewAssignmentJpaEntity::getId,
                ReviewAssignment::getId,
                ChangeJpaUpdater::updateReviewAssignment,
                reviewAssignment -> createReviewAssignment(reviewAssignment, newAction)
        );

        return newAction;
    }

    static ReviewAssignmentJpaEntity createReviewAssignment(ReviewAssignment domain, ActionJpaEntity parentAction) {
        return ReviewAssignmentJpaEntity.builder()
                .id(domain.getId())
                .action(parentAction)
                .teamLeadId(domain.getTeamLeadId().value())
                .assignedAt(domain.getAssignedAt())
                .previousAssignmentId(domain.getPreviousAssignmentId() == null
                        ? null
                        : domain.getPreviousAssignmentId().value())
                .reviewDecision(domain.getDecisionStatus())
                .reviewedAt(domain.getReviewedAt())
                .justification(domain.getJustification())
                .build();
    }

    static AttachmentJpaEntity createAttachment(Attachment domain, ChangeJpaEntity parentChange) {
        return AttachmentJpaEntity.builder()
                .id(domain.getId())
                .change(parentChange)
                .name(domain.getName().value())
                .extension(domain.getExtension().value())
                .storagePath(domain.getStoragePath())
                .build();
    }
}
