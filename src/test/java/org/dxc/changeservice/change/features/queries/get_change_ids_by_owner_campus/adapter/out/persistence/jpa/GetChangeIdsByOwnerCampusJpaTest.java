package org.dxc.changeservice.change.features.queries.get_change_ids_by_owner_campus.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.PageResult;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GetChangeIdsByOwnerCampusJpa persistence adapter")
@Import(GetChangeIdsByOwnerCampusJpa.class)
class GetChangeIdsByOwnerCampusJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private GetChangeIdsByOwnerCampusJpa adapter;

    @Test
    void given_active_changes_for_multiple_campuses_when_ids_are_requested_then_only_matching_active_ids_are_returned_in_stable_order() {
        UUID newestMatchingId = UUID.randomUUID();
        UUID olderMatchingId = UUID.randomUUID();
        UUID otherCampusId = UUID.randomUUID();
        UUID deletedId = UUID.randomUUID();
        insertChange(newestMatchingId, "CHG-202605-0001", "Newest matching", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T10:00:00Z"));
        insertChange(olderMatchingId, "CHG-202605-0002", "Older matching", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T09:00:00Z"));
        insertChange(otherCampusId, "CHG-202605-0003", "Other campus", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T11:00:00Z"));
        insertChange(deletedId, "CHG-202605-0004", "Deleted", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T12:00:00Z"));
        jdbcTemplate.update("UPDATE changes SET owner_campus_id = 'campus-2' WHERE id = ?", otherCampusId);
        jdbcTemplate.update("UPDATE changes SET is_deleted = true WHERE id = ?", deletedId);

        PageResult<UUID> result = adapter.findActiveIdsByOwnerCampusId(
                CampusId.of("owner-campus-1"), PageQuery.of(0, 100));

        assertThat(result.content()).containsExactly(newestMatchingId, olderMatchingId);
        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.sorts()).extracting(SortQuery::field).containsExactly("createdAt", "id");
    }

    @Test
    void given_no_changes_for_owner_campus_when_ids_are_requested_then_empty_page_result_is_returned() {
        PageResult<UUID> result = adapter.findActiveIdsByOwnerCampusId(
                CampusId.of("owner-campus-empty"), PageQuery.of(0, 100));

        assertThat(result.content()).isEmpty();
        assertThat(result.totalElements()).isZero();
    }
}
