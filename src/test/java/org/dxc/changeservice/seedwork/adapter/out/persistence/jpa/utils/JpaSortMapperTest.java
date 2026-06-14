package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.utils;

import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("JpaSortMapper persistence utility")
class JpaSortMapperTest {

    @Test
    void given_no_requested_sort_when_mapped_then_default_sort_is_used() {
        PageQuery request = PageQuery.of(0, 20);

        Sort sort = JpaSortMapper.toSpringSort(
                request,
                Map.of("createdAt", "createdAt"),
                SortQuery.desc("createdAt")
        );

        Sort.Order order = sort.getOrderFor("createdAt");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.DESC);
    }

    @Test
    void given_allowed_requested_sort_when_mapped_then_requested_sort_is_used() {
        PageQuery request = new PageQuery(0, 20, List.of(SortQuery.asc("title")));

        Sort sort = JpaSortMapper.toSpringSort(
                request,
                Map.of("title", "title"),
                SortQuery.desc("createdAt")
        );

        Sort.Order order = sort.getOrderFor("title");
        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void given_unsupported_sort_field_when_mapped_then_exception_is_thrown() {
        PageQuery request = new PageQuery(0, 20, List.of(SortQuery.asc("unsupported")));

        assertThatThrownBy(() -> JpaSortMapper.toSpringSort(
                request,
                Map.of("title", "title"),
                SortQuery.desc("title")
        ))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Unsupported sorts field: unsupported");
    }
}
