package org.dxc.changeservice.change.domain.valueobjects;

import org.dxc.changeservice.change.domain.policy.DomainConstraints;
import org.dxc.changeservice.seedwork.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.change.domain.valueobjects.ValueObjectTestFixtures.nullString;

@DisplayName("Title value object")
class TitleTest {

    @Test
    void given_title_with_extra_whitespace_when_created_then_value_is_normalized() {
        Title title = Title.of("  Replace   database\ncluster  ");
        Title expected = Title.of("Replace database cluster");

        assertThat(title.value()).isEqualTo("Replace database cluster");
        assertThat(title)
                .isEqualTo(expected)
                .hasSameHashCodeAs(expected);
    }

    @Test
    void given_different_titles_when_compared_then_they_are_not_equal() {
        Title title = Title.of("Replace database cluster");

        assertThat(title)
                .isNotEqualTo(Title.of("Upgrade network switch"))
                .isNotEqualTo("Replace database cluster");
    }

    @Test
    void given_title_at_max_length_when_created_then_it_is_accepted() {
        String value = "a".repeat(DomainConstraints.TITLE_MAX_LENGTH);

        assertThat(Title.of(value).value()).isEqualTo(value);
    }

    @Test
    void given_invalid_title_when_created_then_invalid_value_object_exception_is_thrown() {
        String nullValue = nullString();
        String tooLongValue = "a".repeat(DomainConstraints.TITLE_MAX_LENGTH + 1);

        assertThatThrownBy(() -> Title.of(nullValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> Title.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> Title.of(tooLongValue))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE);
        assertThatThrownBy(() -> Title.of("Unsafe <script>"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_PATTERN_UNMATCHED_MESSAGE);
    }
}
