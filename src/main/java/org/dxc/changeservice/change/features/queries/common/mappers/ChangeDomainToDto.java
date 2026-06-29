package org.dxc.changeservice.change.features.queries.common.mappers;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.change.features.queries.common.dtos.*;
import org.dxc.changeservice.change.features.queries.common.dtos.UserResponse;

import java.util.List;

/**
 * Mapper used by feature queries to build DTO responses.
 *
 * @author SAADEN Yassin
 */
public class ChangeDomainToDto {

    // -------------------------------------------------------------------------
    // From domain aggregate (detail endpoints)
    // -------------------------------------------------------------------------

    /**
     * Maps the aggregate to a detail response.
     *
     * @param change change
     * @param user user
     * @return the converted
     */
    public static ChangeDetailResponse toDetailResponse(Change change, UserResponse user) {
        return new ChangeDetailResponse(
                change.getId(),
                change.getKey().value(),
                change.getTitle().value(),
                change.getDescription().value().orElse(null),
                change.getStatus().name(),
                change.getProbability().name(),
                change.getImpactLevel().name(),
                change.getRiskAssessment().score(),
                change.getRiskAssessment().level().name(),
                change.getChangeLeadId().value(),
                user != null ? user.firstName() : null,
                user != null ? user.lastName() : null,
                change.getCreatedAt(),
                change.getSubmittedAt(),
                toActionDetailResponses(change.getActions()),
                toAttachmentResponses(change.getAttachments())
        );
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private static List<ActionDetailResponse> toActionDetailResponses(List<Action> actions) {
        return actions.stream().map(ChangeDomainToDto::toActionDetailResponse).toList();
    }

    private static ActionDetailResponse toActionDetailResponse(Action action) {
        return new ActionDetailResponse(
                action.getId(),
                action.getTitle().value(),
                action.getDescription().value().orElse(null),
                action.getRollbackPlan().value().orElse(null),
                action.getStatus().name(),
                action.hasUnsubmittedChanges(),
                action.getCreatedAt(),
                action.getTeamLeadAssignments().stream()
                        .map(assignment -> toReviewAssignmentResponse(action, assignment))
                        .toList()
        );
    }


    private static ReviewAssignmentResponse toReviewAssignmentResponse(Action action,
                                                                       ReviewAssignment reviewAssignment) {
        return new ReviewAssignmentResponse(
                reviewAssignment.getId(),
                reviewAssignment.getPreviousAssignmentId() == null
                        ? null
                        : reviewAssignment.getPreviousAssignmentId().value(),
                reviewAssignment.getTeamLeadId().value(),
                reviewAssignment.getAssignedAt(),
                reviewAssignment.getDecisionStatus() != null ? reviewAssignment.getDecisionStatus().name() : null,
                reviewAssignment.getReviewedAt(),
                reviewAssignment.getJustification(),
                reviewAssignment.isPending(),
                action.isAssignmentActive(reviewAssignment.getId())
        );
    }

    private static List<AttachmentResponse> toAttachmentResponses(List<Attachment> attachments) {
        return attachments.stream().map(ChangeDomainToDto::toAttachmentResponse).toList();
    }

    private static AttachmentResponse toAttachmentResponse(Attachment attachment) {
        return new AttachmentResponse(
                attachment.getId(),
                attachment.getFilename(),
                attachment.getName().value(),
                attachment.getExtension().value()
        );
    }
}
