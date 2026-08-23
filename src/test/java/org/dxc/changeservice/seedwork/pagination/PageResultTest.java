package org.dxc.changeservice.seedwork.pagination.pagination;

import org.dxc.changeservice.seedwork.pagination.PageResult;
import org.dxc.changeservice.seedwork.pagination.SortQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PageResult pagination value")
class PageResultTest {

    @Test
    void given_null_content_and_sorts_when_page_result_is_created_then_empty_lists_are_used() {
        PageResult<String> result = new PageResult<>(null, 0, 20, 0, null);

        assertThat(result.content()).isEmpty();
        assertThat(result.sorts()).isEmpty();
    }

    @Test
    void given_page_size_zero_when_total_pages_is_calculated_then_one_page_is_returned() {
        PageResult<String> result = new PageResult<>(List.of(), 0, 0, 25, List.of());

        assertThat(result.totalPages()).isEqualTo(1);
        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void given_more_results_after_current_page_when_has_next_is_called_then_true_is_returned() {
        PageResult<String> result = new PageResult<>(List.of("a", "b"), 0, 2, 5, List.of(SortQuery.asc("title")));

        assertThat(result.totalPages()).isEqualTo(3);
        assertThat(result.hasNext()).isTrue();
    }

    @Test
    void given_last_page_when_has_next_is_called_then_false_is_returned() {
        PageResult<String> result = new PageResult<>(List.of("e"), 2, 2, 5, List.of(SortQuery.asc("title")));

        assertThat(result.hasNext()).isFalse();
    }

    @Test
    void given_page_result_when_mapped_then_content_is_projected_and_metadata_is_preserved() {
        PageResult<String> result = new PageResult<>(List.of("change"), 1, 10, 25, List.of(SortQuery.desc("createdAt")));

        PageResult<Integer> mapped = result.map(String::length);

        assertThat(mapped.content()).containsExactly(6);
        assertThat(mapped.pageNumber()).isEqualTo(1);
        assertThat(mapped.pageSize()).isEqualTo(10);
        assertThat(mapped.totalElements()).isEqualTo(25);
        assertThat(mapped.sorts()).containsExactly(SortQuery.desc("createdAt"));
    }
}
