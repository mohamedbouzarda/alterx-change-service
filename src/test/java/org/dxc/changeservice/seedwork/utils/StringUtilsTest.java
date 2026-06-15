package org.dxc.changeservice.seedwork.utils;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("StringUtils utility")
class StringUtilsTest {

    @Test
    void given_null_or_empty_text_when_capitalized_then_original_value_is_returned() {
        assertThat(StringUtils.capitalizeFirstLetter(null)).isNull();
        assertThat(StringUtils.capitalizeFirstLetter("")).isEmpty();
    }

    @Test
    void given_text_when_capitalized_then_first_letter_is_uppercase() {
        assertThat(StringUtils.capitalizeFirstLetter("change")).isEqualTo("Change");
    }

    @Test
    void given_null_or_blank_text_when_normalized_then_null_is_returned() {
        assertThat(StringUtils.normalize(null)).isNull();
        assertThat(StringUtils.normalize(" \n\t ")).isNull();
    }

    @Test
    void given_text_with_extra_whitespace_when_normalized_then_internal_whitespace_is_collapsed() {
        assertThat(StringUtils.normalize("  deploy   release\nwindow  ")).isEqualTo("deploy release window");
    }
}
