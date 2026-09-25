package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.domain.valueobjects.*;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;

/**
 * Reconstitutes a Change aggregate from a JPA entity graph.
 */
public final class ChangeDomainReconstitutor {

    private ChangeDomainReconstitutor() {}

    /**
     * Reconstitutes a Change domain aggregate from its JPA persistence representation.
     *
     * @param jpa the source ChangeJpaEntity
     * @return the reconstituted Change domain aggregate
     */
    public static Change toDomain(ChangeJpaEntity jpa) {
        return Change.reconstitute(
                jpa.getId(),
                ChangeKey.of(jpa.getChangeKey()),
                Title.of(jpa.getTitle()),
                jpa.getDescription() != null
                        ? Description.required(jpa.getDescription())
                        : Description.empty(),
                CampusId.of(jpa.getClientCampusId()),
                CampusId.of(jpa.getOwnerCampusId()),
                jpa.getStatus(),
                jpa.getProbability(),
                jpa.getImpactLevel(),
                ChangeLeadId.of(jpa.getChangeLeadId()),
                jpa.getCreatedAt(),
                buildActionCollection(jpa),
                buildAttachmentCollection(jpa)
        );
    }

    private static ActionCollection buildActionCollection(ChangeJpaEntity jpa) {
        if (jpa.getActions() == null || jpa.getActions().isEmpty()) {
            return ActionCollection.empty();
        }
        return ActionCollection.of(
                jpa.getActions().stream()
                        .map(ChangeDomainReconstitutor::toDomainAction)
                        .toArray(Action[]::new)
        );
    }

    private static Action toDomainAction(ActionJpaEntity jpa) {
        return Action.reconstitute(
                jpa.getId(),
                jpa.getActionKey() != null ? ActionKey.of(jpa.getActionKey()) : null,
                Title.of(jpa.getTitle()),
                jpa.getDescription() != null
                        ? Description.required(jpa.getDescription())
                        : Description.empty(),
                jpa.getRollbackPlan() != null
                        ? RollbackPlan.required(jpa.getRollbackPlan())
                        : RollbackPlan.empty(),
                jpa.getStatus(),
                buildAssignmentCollection(jpa),
                jpa.getCreatedAt()
        );
    }

    private static ReviewAssignmentCollection buildAssignmentCollection(ActionJpaEntity jpa) {
        if (jpa.getReviewAssignments() == null || jpa.getReviewAssignments().isEmpty()) {
            return ReviewAssignmentCollection.empty();
        }
        return ReviewAssignmentCollection.of(
                jpa.getReviewAssignments().stream()
                        .map(ChangeDomainReconstitutor::toDomainReviewAssignment)
                        .toList()
        );
    }

    private static ReviewAssignment toDomainReviewAssignment(ReviewAssignmentJpaEntity jpa) {
        return ReviewAssignment.reconstitute(
                jpa.getId(),
                TeamLeadId.of(jpa.getTeamLeadId()),
                jpa.getAssignedAt(),
                jpa.getPreviousAssignmentId() == null
                        ? null
                        : PreviousAssignmentId.of(jpa.getPreviousAssignmentId()),
                jpa.getReviewDecision(),
                jpa.getReviewedAt(),
                jpa.getJustification()
        );
    }

    private static AttachmentCollection buildAttachmentCollection(ChangeJpaEntity jpa) {
        if (jpa.getAttachments() == null || jpa.getAttachments().isEmpty()) {
            return AttachmentCollection.empty();
        }
        return AttachmentCollection.of(
                jpa.getAttachments().stream()
                        .map(ChangeDomainReconstitutor::toDomainAttachment)
                        .toArray(Attachment[]::new)
        );
    }

    private static Attachment toDomainAttachment(AttachmentJpaEntity jpa) {
        return Attachment.reconstitute(
                jpa.getId(),
                AttachmentName.of(jpa.getName()),
                AttachmentExtension.of(jpa.getExtension()),
                jpa.getStoragePath()
        );
    }
}
