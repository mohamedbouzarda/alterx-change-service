package org.dxc.changeservice.change.adapter.out.persistence.jpa.mapper;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ActionJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.AttachmentJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ChangeJpaEntity;
import org.dxc.changeservice.change.adapter.out.persistence.jpa.entities.ReviewAssignmentJpaEntity;
import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.entities.ReviewAssignment;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils.CollectionSynchronizer;

/**
 * Merges a Change aggregate into an existing Hibernate-tracked JPA graph.
 */
public final class ChangeJpaUpdater {

    private ChangeJpaUpdater() {}

    /**
     * Handles the update jpa entity request.
     *
     * @param domain domain
     * @param existingJpa existing jpa
     */
    public static void updateJpaEntity(Change domain, ChangeJpaEntity existingJpa) {
        existingJpa.setTitle(domain.getTitle().value());
        existingJpa.setDescription(domain.getDescription().asString());
        existingJpa.setStatus(domain.getStatus());
        existingJpa.setProbability(domain.getProbability());
        existingJpa.setImpactLevel(domain.getImpactLevel());
        existingJpa.setRiskScore(domain.getRiskAssessment().score());
        existingJpa.setRiskLevel(domain.getRiskAssessment().level());
        existingJpa.setChangeLeadId(domain.getChangeLeadId().value());
        existingJpa.setSubmittedAt(domain.getSubmittedAt());

        CollectionSynchronizer.synchronize(
                existingJpa.getActions(),
                domain.getActions(),
                ActionJpaEntity::getId,
                Action::getId,
                ChangeJpaUpdater::updateAction,
                domainAction -> ChangeJpaMapper.createAction(domainAction, existingJpa)
        );

        CollectionSynchronizer.synchronize(
                existingJpa.getAttachments(),
                domain.getAttachments(),
                AttachmentJpaEntity::getId,
                Attachment::getId,
                ChangeJpaUpdater::updateAttachment,
                domainAttachment -> ChangeJpaMapper.createAttachment(domainAttachment, existingJpa)
        );
    }

    private static void updateAction(Action domainAction, ActionJpaEntity jpaAction) {
        jpaAction.setTitle(domainAction.getTitle().value());
        jpaAction.setDescription(domainAction.getDescription().value().orElse(null));
        jpaAction.setRollbackPlan(domainAction.getRollbackPlan().value().orElse(null));
        jpaAction.setStatus(domainAction.getStatus());
        jpaAction.setUnsubmittedChanges(domainAction.hasUnsubmittedChanges());

        CollectionSynchronizer.synchronize(
                jpaAction.getReviewAssignments(),
                domainAction.getTeamLeadAssignments(),
                ReviewAssignmentJpaEntity::getId,
                ReviewAssignment::getId,
                ChangeJpaUpdater::updateReviewAssignment,
                reviewAssignment -> ChangeJpaMapper.createReviewAssignment(reviewAssignment, jpaAction)
        );
    }

    static void updateReviewAssignment(ReviewAssignment domain, ReviewAssignmentJpaEntity jpa) {
        jpa.setTeamLeadId(domain.getTeamLeadId().value());
        jpa.setReviewDecision(domain.getDecisionStatus());
        jpa.setReviewedAt(domain.getReviewedAt());
        jpa.setJustification(domain.getJustification());
    }

    private static void updateAttachment(Attachment domain, AttachmentJpaEntity jpa) {
        jpa.setName(domain.getName().value());
        jpa.setExtension(domain.getExtension().value());
        jpa.setStoragePath(domain.getStoragePath());
    }
}
