package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.domain.valueobjects.ActionCollection;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentCollection;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.PreviousAssignmentId;
import org.dxc.changeservice.change.domain.valueobjects.ReviewAssignmentCollection;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;

/**
 * Reconstitutes domain aggregates from persisted JPA entity graphs.
 */
public final class ChangeDomainReconstitutor {

    private ChangeDomainReconstitutor() {}

    /**
     * Maps the persistence model back to the domain model.
     *
     * @param jpa jpa
     * @return the converted
     */
    public static Change toDomain(ChangeJpaEntity jpa) {
        return Change.reconstitute(
                jpa.getId(),
                ChangeKey.of(jpa.getChangeKey()),
                Title.of(jpa.getTitle()),
                jpa.getDescription() != null
                        ? Description.required(jpa.getDescription())
                        : Description.empty(),
                ChangeClientCampusId.of(jpa.getChangeClientCampusId()),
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
