package org.dxc.changeservice.change.features.queries.common.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ChangeDetailJpa persistence adapter")
@Import(ChangeDetailJpa.class)
class ChangeDetailJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ChangeDetailJpa adapter;

    @Test
    void given_active_change_with_children_when_detail_is_requested_then_core_fields_and_counts_are_returned() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0001", "Gateway update", ChangeStatus.TEAM_REVIEW,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        insertAction(UUID.randomUUID(), changeId, "Prepare rollout", ActionStatus.IN_REVIEW,
                Instant.parse("2026-05-25T09:00:00Z"));
        insertAction(UUID.randomUUID(), changeId, "Execute rollout", ActionStatus.READY_FOR_EXECUTION,
                Instant.parse("2026-05-25T10:00:00Z"));
        insertAttachment(UUID.randomUUID(), changeId, "plan.pdf", Instant.parse("2026-05-25T11:00:00Z"));

        var detail = adapter.findById(changeId);

        assertThat(detail).isPresent().get().satisfies(projection -> {
            assertThat(projection.getId()).isEqualTo(changeId);
            assertThat(projection.getChangeKey()).isEqualTo("CHG-202605-0001");
            assertThat(projection.getActionCount()).isEqualTo(2);
            assertThat(projection.getAttachmentCount()).isEqualTo(1);
        });
    }

    @Test
    void given_soft_deleted_change_when_detail_is_requested_then_no_detail_is_returned() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0001", "Deleted change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));
        jdbcTemplate.update("UPDATE changes SET is_deleted = true WHERE id = ?", changeId);

        assertThat(adapter.findById(changeId)).isEmpty();
        assertThat(adapter.findByKey("CHG-202605-0001")).isEmpty();
    }
}
