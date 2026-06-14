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

        assertThat(title.value()).isEqualTo("Replace database cluster");
        assertThat(title).isEqualTo(Title.of("Replace database cluster"));
    }

    @Test
    void given_invalid_title_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> Title.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> Title.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> Title.of("a".repeat(DomainConstraints.TITLE_MAX_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_MAX_LENGTH_EXCEEDED_MESSAGE);
        assertThatThrownBy(() -> Title.of("Unsafe <script>"))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.TITLE_PATTERN_UNMATCHED_MESSAGE);
    }
}
