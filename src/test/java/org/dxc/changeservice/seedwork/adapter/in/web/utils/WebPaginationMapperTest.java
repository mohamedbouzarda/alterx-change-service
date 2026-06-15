package org.dxc.changeservice.seedwork.adapter.in.web.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.SortDirection;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("WebPaginationMapper web utility")
class WebPaginationMapperTest {

    @Test
    void given_no_sort_parameters_when_mapped_then_page_query_has_empty_sort() {
        PageQuery query = WebPaginationMapper.toPageQuery(1, 25, null);

        assertThat(query.pageNumber()).isEqualTo(1);
        assertThat(query.pageSize()).isEqualTo(25);
        assertThat(query.sorts()).isEmpty();
    }

    @Test
    void given_empty_sort_parameters_when_mapped_then_page_query_has_empty_sort() {
        PageQuery query = WebPaginationMapper.toPageQuery(1, 25, List.of());

        assertThat(query.sorts()).isEmpty();
    }

    @Test
    void given_sort_parameters_when_mapped_then_sort_orders_are_parsed() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, List.of("createdAt,desc", "title,asc", " "));

        assertThat(query.sorts()).hasSize(2);
        assertThat(query.sorts().getFirst().field()).isEqualTo("createdAt");
        assertThat(query.sorts().getFirst().direction()).isEqualTo(SortDirection.DESC);
        assertThat(query.sorts().get(1).field()).isEqualTo("title");
        assertThat(query.sorts().get(1).direction()).isEqualTo(SortDirection.ASC);
    }

    @Test
    void given_spring_bound_split_sort_parameters_when_mapped_then_sort_orders_are_parsed() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, List.of("createdAt", "desc", "title", "asc"));

        assertThat(query.sorts()).hasSize(2);
        assertThat(query.sorts().getFirst().field()).isEqualTo("createdAt");
        assertThat(query.sorts().getFirst().direction()).isEqualTo(SortDirection.DESC);
        assertThat(query.sorts().get(1).field()).isEqualTo("title");
        assertThat(query.sorts().get(1).direction()).isEqualTo(SortDirection.ASC);
    }

    @Test
    void given_even_sort_parameters_without_direction_pairs_when_mapped_then_values_are_parsed_as_independent_sorts() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, List.of("createdAt", "title"));

        assertThat(query.sorts()).hasSize(2);
        assertThat(query.sorts().getFirst().field()).isEqualTo("createdAt");
        assertThat(query.sorts().getFirst().direction()).isEqualTo(SortDirection.ASC);
        assertThat(query.sorts().get(1).field()).isEqualTo("title");
        assertThat(query.sorts().get(1).direction()).isEqualTo(SortDirection.ASC);
    }

    @Test
    void given_split_sort_parameters_with_null_direction_when_mapped_then_values_are_parsed_as_independent_sorts() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, Arrays.asList("createdAt", null));

        assertThat(query.sorts()).hasSize(1);
        assertThat(query.sorts().getFirst().field()).isEqualTo("createdAt");
        assertThat(query.sorts().getFirst().direction()).isEqualTo(SortDirection.ASC);
    }

    @Test
    void given_sort_with_uppercase_desc_when_mapped_then_direction_is_descending() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, List.of("createdAt,DESC"));

        assertThat(query.sorts()).singleElement()
                .satisfies(sort -> {
                    assertThat(sort.field()).isEqualTo("createdAt");
                    assertThat(sort.direction()).isEqualTo(SortDirection.DESC);
                });
    }

    @Test
    void given_sort_without_direction_when_mapped_then_direction_defaults_to_ascending() {
        PageQuery query = WebPaginationMapper.toPageQuery(0, 20, List.of("riskScore"));

        assertThat(query.sorts()).singleElement()
                .satisfies(sort -> {
                    assertThat(sort.field()).isEqualTo("riskScore");
                    assertThat(sort.direction()).isEqualTo(SortDirection.ASC);
                });
    }
}
