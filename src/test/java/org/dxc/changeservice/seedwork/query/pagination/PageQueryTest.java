package org.dxc.changeservice.seedwork.query.pagination;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("PageQuery pagination value")
class PageQueryTest {

    @Test
    void given_sort_varargs_when_page_query_is_created_then_sort_options_are_preserved() {
        PageQuery pageQuery = PageQuery.of(
                0,
                20,
                SortQuery.asc("title"),
                SortQuery.desc("createdAt"));

        assertThat(pageQuery.sorts()).containsExactly(
                SortQuery.asc("title"),
                SortQuery.desc("createdAt"));
    }

    @Test
    void given_null_sort_varargs_when_page_query_is_created_then_sort_is_empty() {
        PageQuery pageQuery = PageQuery.of(0, 20, (SortQuery[]) null);

        assertThat(pageQuery.sorts()).isEmpty();
    }
}
