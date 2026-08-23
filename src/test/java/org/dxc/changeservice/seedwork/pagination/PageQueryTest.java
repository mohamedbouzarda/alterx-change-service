package org.dxc.changeservice.seedwork.pagination.pagination;

import org.dxc.changeservice.seedwork.pagination.PageQuery;
import org.dxc.changeservice.seedwork.pagination.SortDirection;
import org.dxc.changeservice.seedwork.pagination.SortQuery;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("PageQuery pagination value")
class PageQueryTest {

    @Test
    void given_valid_page_without_sort_when_page_query_is_created_then_sort_options_are_empty() {
        PageQuery pageQuery = PageQuery.of(0, 100);

        assertThat(pageQuery.pageNumber()).isZero();
        assertThat(pageQuery.pageSize()).isEqualTo(100);
        assertThat(pageQuery.sorts()).isEmpty();
    }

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

    @Test
    void given_null_sort_list_when_page_query_is_created_then_sort_is_empty() {
        PageQuery pageQuery = new PageQuery(0, 20, null);

        assertThat(pageQuery.sorts()).isEmpty();
    }

    @Test
    void given_sort_field_with_whitespace_when_sort_query_is_created_then_field_is_stripped() {
        SortQuery sortQuery = new SortQuery(" title ", null);

        assertThat(sortQuery.field()).isEqualTo("title");
        assertThat(sortQuery.direction()).isEqualTo(SortDirection.ASC);
    }

    @Test
    void given_invalid_page_number_when_page_query_is_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> PageQuery.of(-1, 20))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page number must be >= 0.");
    }

    @Test
    void given_invalid_page_size_when_page_query_is_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> PageQuery.of(0, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must be between 1 and 100.");

        assertThatThrownBy(() -> PageQuery.of(0, 101))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Page size must be between 1 and 100.");
    }

    @Test
    void given_blank_sort_field_when_sort_query_is_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> SortQuery.asc(" "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sort field must not be blank.");
    }

    @Test
    void given_null_sort_field_when_sort_query_is_created_then_exception_is_thrown() {
        assertThatThrownBy(() -> SortQuery.desc(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Sort field must not be blank.");
    }
}
