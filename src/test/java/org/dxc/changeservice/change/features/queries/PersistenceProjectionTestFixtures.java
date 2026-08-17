package org.dxc.changeservice.change.features.queries;

import org.dxc.changeservice.change.features.queries.filter_actions.application.projections.ActionSummaryProjection;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.change.features.queries.filter_review_assignments.application.projections.ReviewAssignmentSummaryProjection;

import java.util.UUID;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public final class PersistenceProjectionTestFixtures {

    private PersistenceProjectionTestFixtures() {
    }

    public static ChangeSummaryProjection changeSummary(UUID id, String title) {
        ChangeSummaryProjection projection = mock(ChangeSummaryProjection.class);
        when(projection.getId()).thenReturn(id);
        when(projection.getTitle()).thenReturn(title);
        return projection;
    }

    public static ActionSummaryProjection actionSummary(UUID id, String title) {
        ActionSummaryProjection projection = mock(ActionSummaryProjection.class);
        when(projection.getId()).thenReturn(id);
        when(projection.getTitle()).thenReturn(title);
        return projection;
    }

    public static ReviewAssignmentSummaryProjection reviewAssignmentSummary(UUID id, String teamLeadId) {
        ReviewAssignmentSummaryProjection projection = mock(ReviewAssignmentSummaryProjection.class);
        when(projection.getId()).thenReturn(id);
        when(projection.getTeamLeadId()).thenReturn(teamLeadId);
        return projection;
    }
}
