package org.dxc.changeservice.change.features.queries.get_my_changes.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.queries.common.projections.ChangeSummaryProjection;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetMyChangesJpa persistence adapter")
@Import(GetMyChangesJpa.class)
class GetMyChangesJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetMyChangesJpa adapter;

    @Test
    void given_change_lead_id_when_find_by_change_lead_then_matching_changes_are_projected_in_created_desc_order() {
        UUID olderChangeId = UUID.randomUUID();
        UUID newerChangeId = UUID.randomUUID();
        UUID otherLeadChangeId = UUID.randomUUID();
        insertChange(olderChangeId, "CHG-202605-0001", "Older change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertChange(newerChangeId, "CHG-202605-0002", "Newer change", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"));
        insertChange(otherLeadChangeId, "CHG-202605-0003", "Other lead change", ChangeStatus.DRAFT,
                "lead-2", Instant.parse("2026-05-25T10:00:00Z"));
        insertAction(UUID.randomUUID(), newerChangeId, "Prepare rollout", org.dxc.changeservice.change.domain.enums.ActionStatus.DRAFT,
                Instant.parse("2026-05-25T09:05:00Z"));
        insertAttachment(UUID.randomUUID(), newerChangeId, "plan.pdf", Instant.parse("2026-05-25T09:06:00Z"));

        PageResult<ChangeSummaryProjection> result = adapter.findByChangeLeadId("lead-1", PageQuery.of(0, 20));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(ChangeSummaryProjection::getId)
                .containsExactly(newerChangeId, olderChangeId);
        assertThat(result.content().getFirst().getActionCount()).isEqualTo(1);
        assertThat(result.content().getFirst().getAttachmentCount()).isEqualTo(1);
    }
}
