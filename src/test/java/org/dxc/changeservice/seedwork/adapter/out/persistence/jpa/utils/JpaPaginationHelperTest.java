package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("JpaPaginationHelper persistence utility")
class JpaPaginationHelperTest {

    @Test
    void given_entity_page_when_two_phase_query_runs_then_projections_are_reordered_to_match_entities() {
        UUID firstId = UUID.randomUUID();
        UUID secondId = UUID.randomUUID();
        PageQuery request = PageQuery.of(0, 20);

        PageResult<ProjectionItem> result = JpaPaginationHelper.executeTwoPhaseQuery(
                new PageImpl<>(List.of(new EntityItem(firstId), new EntityItem(secondId)), PageRequest.of(0, 20), 2),
                EntityItem::id,
                ids -> List.of(new ProjectionItem(secondId, "second"), new ProjectionItem(firstId, "first")),
                ProjectionItem::id,
                request
        );

        assertThat(result.content())
                .extracting(ProjectionItem::name)
                .containsExactly("first", "second");
        assertThat(result.totalElements()).isEqualTo(2);
    }

    @Test
    void given_empty_entity_page_when_two_phase_query_runs_then_projection_fetcher_is_not_called() {
        PageQuery request = PageQuery.of(1, 20);

        PageResult<ProjectionItem> result = JpaPaginationHelper.executeTwoPhaseQuery(
                new PageImpl<EntityItem>(List.of(), PageRequest.of(1, 20), 0),
                EntityItem::id,
                ids -> {
                    throw new AssertionError("Projection fetcher should not run for an empty page");
                },
                ProjectionItem::id,
                request
        );

        assertThat(result.content()).isEmpty();
        assertThat(result.pageNumber()).isEqualTo(1);
        assertThat(result.totalElements()).isZero();
    }

    private record EntityItem(UUID id) {
    }

    private record ProjectionItem(UUID id, String name) {
    }
}
