package org.dxc.changeservice.change.features.queries.filter_deleted_changes.adapter.out.persistence.jdbc;

import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.features.queries.filter_deleted_changes.application.DeletedChangeFilter;
import org.dxc.changeservice.shared.pagination.PageQuery;
import org.dxc.changeservice.shared.pagination.SortQuery;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.Instant;
import java.sql.Timestamp;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("FilterDeletedChangesJdbc persistence adapter")
@Import(FilterDeletedChangesJdbc.class)
class FilterDeletedChangesJdbcTest extends PostgresJpaAdapterTestSupport {
    @Autowired private FilterDeletedChangesJdbc adapter;

    @Test
    void given_own_deleted_changes_when_filtered_then_search_dates_sort_and_pagination_are_applied() {
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        UUID active = UUID.randomUUID();
        UUID anotherLead = UUID.randomUUID();
        insertChange(first, "CHG-202609-0001", "Gateway retirement", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-01T08:00:00Z"));
        insertChange(second, "CHG-202609-0002", "Gateway replacement", ChangeStatus.TEAM_REVIEW, "lead-1",
                Instant.parse("2026-09-02T08:00:00Z"));
        insertChange(active, "CHG-202609-0003", "Gateway active", ChangeStatus.DRAFT, "lead-1",
                Instant.parse("2026-09-03T08:00:00Z"));
        insertChange(anotherLead, "CHG-202609-0004", "Gateway another", ChangeStatus.DRAFT, "lead-2",
                Instant.parse("2026-09-04T08:00:00Z"));
        delete(first, Instant.parse("2026-09-10T08:00:00Z"));
        delete(second, Instant.parse("2026-09-11T08:00:00Z"));
        delete(anotherLead, Instant.parse("2026-09-12T08:00:00Z"));

        var result = adapter.filter(new DeletedChangeFilter(
                        null, null, null, null, null, null, null, null,
                        "CHG-202609", "gateway", null, null, null,
                        Instant.parse("2026-09-10T00:00:00Z"), Instant.parse("2026-09-11T23:59:59Z")),
                "lead-1", PageQuery.of(0, 1, SortQuery.desc("deletedAt")));

        assertThat(result.totalElements()).isEqualTo(2);
        assertThat(result.content()).extracting(item -> item.id()).containsExactly(second);
        assertThat(result.content().getFirst().deletedAt()).isEqualTo(Instant.parse("2026-09-11T08:00:00Z"));
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    void given_unsupported_sort_when_filtering_deleted_changes_then_rejects_it() {
        assertThat(org.assertj.core.api.ThrowableAssert.catchThrowable(() -> adapter.filter(
                new DeletedChangeFilter(null, null, null, null, null, null, null, null,
                        null, null, null, null, null, null, null),
                "lead-1", PageQuery.of(0, 20, SortQuery.asc("changeLeadId")))))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unsupported sorts field.");
    }

    private void delete(UUID id, Instant deletedAt) {
        jdbcTemplate.update("UPDATE changes SET is_deleted = true, deleted_at = ? WHERE id = ?", Timestamp.from(deletedAt), id);
    }
}
