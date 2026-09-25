package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.entities.Action;
import org.dxc.changeservice.change.domain.entities.Attachment;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;

import java.time.Instant;
import java.util.Collections;
import java.util.UUID;

final class ValueObjectTestFixtures {

    private ValueObjectTestFixtures() {
    }

    static Action action(String title) {
        return Action.createActionStepBuilder()
                .key(ActionKey.of("CHG-202605-0001-ACT-01"))
                .title(Title.of(title))
                .description(Description.required("Description for " + title))
                .rollbackPlan(RollbackPlan.required("Rollback " + title))
                .build();
    }

    static Action reconstitutedAction(UUID id, ActionStatus status) {
        return Action.reconstitute(
                id,
                Title.of("Reconstituted " + id),
                Description.required("Description"),
                RollbackPlan.required("Rollback"),
                status,
                ReviewAssignmentCollection.empty(),
                Instant.now()
        );
    }

    static Attachment attachment(String name) {
        return Attachment.create(AttachmentName.of(name), AttachmentExtension.of("pdf"), "changes/" + name + ".pdf");
    }

    static String nullString() {
        return Collections.<String, String>emptyMap().get("missing");
    }

    static Probability nullProbability() {
        return Collections.<String, Probability>emptyMap().get("missing");
    }

    static ImpactLevel nullImpactLevel() {
        return Collections.<String, ImpactLevel>emptyMap().get("missing");
    }
}
