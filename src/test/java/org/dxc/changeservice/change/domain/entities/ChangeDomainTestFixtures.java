package org.dxc.changeservice.change.domain.entities;

import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeClientCampusId;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Description;
import org.dxc.changeservice.change.domain.valueobjects.RollbackPlan;
import org.dxc.changeservice.change.domain.valueobjects.TeamLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;

final class ChangeDomainTestFixtures {

    static final ChangeLeadId CHANGE_LEAD_ID = ChangeLeadId.of("change-lead-1");
    static final TeamLeadId TEAM_LEAD_ID = TeamLeadId.of("team-lead-1");
    static final TeamLeadId OTHER_TEAM_LEAD_ID = TeamLeadId.of("team-lead-2");

    private ChangeDomainTestFixtures() {
    }

    static Change draftChange() {
        return Change.createChangeStepBuilder()
                .key(ChangeKey.of("CHG-202605-0001"))
                .title(Title.of("Replace payment gateway"))
                .description(Description.required("Switch payment gateway with controlled rollout."))
                .probability(Probability.POSSIBLE)
                .impactLevel(ImpactLevel.MAJOR)
                .changeClientCampusId(ChangeClientCampusId.of("campus-1"))
                .changeLeadId(CHANGE_LEAD_ID)
                .build();
    }

    static Action action(String title) {
        return Action.createActionStepBuilder()
                .title(Title.of(title))
                .description(Description.required("Implementation action for " + title))
                .rollbackPlan(RollbackPlan.required("Rollback " + title))
                .build();
    }

    static Change teamReviewChangeWith(Action... actions) {
        Change change = draftChange();
        change.addActions(actions);
        change.startTeamReview();
        return change;
    }

    static Change outsourcingReviewChangeWithApprovedAction() {
        Action action = action("Configure gateway");
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.submitToOutsourcingManager();
        return change;
    }

    static Change readyForImplementationChangeWithApprovedAction(Action action) {
        Change change = teamReviewChangeWith(action);
        change.assignTeamLeadToAction(action.getId(), TEAM_LEAD_ID);
        change.recordTeamLeadDecisionOnAction(action.getId(), TEAM_LEAD_ID, ReviewDecision.APPROVED, "Ready");
        change.submitToOutsourcingManager();
        change.recordOutsourcingManagerDecision(ReviewDecision.APPROVED, "Approved");
        change.markAsScheduled("schedule-1");
        return change;
    }
}
