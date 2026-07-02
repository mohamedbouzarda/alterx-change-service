package org.dxc.changeservice.change.features;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentExtension;
import org.dxc.changeservice.change.domain.valueobjects.AttachmentName;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;

public final class FeatureTestFixtures {

    public static final String CHANGE_LEAD_ID = "change-lead-1";
    public static final String OTHER_CHANGE_LEAD_ID = "change-lead-2";
    public static final String TEAM_LEAD_ID = "team-lead-1";
    public static final String OTHER_TEAM_LEAD_ID = "team-lead-2";

    private FeatureTestFixtures() {
    }

    public static Change draftChange() {
        Change change = Change.createChangeStepBuilder()
                .key(ChangeKey.of("CHG-202605-0001"))
                .title(Title.of("Replace payment gateway"))
                .description(Description.required("Switch payment gateway with controlled rollout."))
                .probability(Probability.POSSIBLE)
                .impactLevel(ImpactLevel.MAJOR)
                .changeClientCampusId(ChangeClientCampusId.of("campus-1"))
                .changeLeadId(ChangeLeadId.of(CHANGE_LEAD_ID))
                .build();
        change.clearDomainEvents();
        return change;
    }

    public static Action action(String title) {
        return Action.createActionStepBuilder()
                .title(Title.of(title))
                .description(Description.required("Description for " + title))
                .rollbackPlan(RollbackPlan.required("Rollback " + title))
                .build();
    }

    public static Attachment attachment(String name, String storagePath) {
        return Attachment.create(AttachmentName.of(name), AttachmentExtension.of("pdf"), storagePath);
    }

    public static Change teamReviewChangeWith(Action... actions) {
        Change change = draftChange();
        change.addActions(actions);
        change.startTeamReview();
        change.clearDomainEvents();
        return change;
    }

    public static Change outsourcingReviewChangeWithApprovedAction(Action action) {
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID));
        change.recordTeamLeadDecisionOnAction(action.getId(), TeamLeadId.of(TEAM_LEAD_ID), ReviewDecision.APPROVED, "Ready");
        change.submitToOutsourcingManager();
        change.clearDomainEvents();
        return change;
    }

    public static Change awaitingSchedulingChangeWithApprovedAction(Action action) {
        Change change = outsourcingReviewChangeWithApprovedAction(action);
        change.recordOutsourcingManagerDecision(ReviewDecision.APPROVED, "Approved");
        change.clearDomainEvents();
        return change;
    }

    public static Change readyForImplementationChangeWithApprovedAction(Action action) {
        Change change = awaitingSchedulingChangeWithApprovedAction(action);
        change.markAsScheduled("schedule-1");
        change.clearDomainEvents();
        return change;
    }

    public static Change inProgressChangeWithApprovedAction(Action action) {
        Change change = readyForImplementationChangeWithApprovedAction(action);
        change.startExecution();
        change.clearDomainEvents();
        return change;
    }
}
