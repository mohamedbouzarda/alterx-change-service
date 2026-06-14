package org.dxc.changeservice.change.features.commands.create_change.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SequenceChangeKeyGeneratorJdbc persistence adapter")
@Import(SequenceChangeKeyGeneratorJdbc.class)
class SequenceChangeKeyGeneratorJdbcTest extends PostgresJdbcAdapterTestSupport {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");

    @Autowired
    private SequenceChangeKeyGeneratorJdbc generator;

    @Test
    void given_no_existing_monthly_sequence_when_next_key_then_first_key_is_inserted() {
        String yearMonth = YearMonth.now().format(MONTH_FORMAT);

        ChangeKey key = generator.nextKey();

        assertThat(key.value()).isEqualTo("CHG-" + yearMonth + "-0001");
        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_monthly_sequence WHERE year_month = ?",
                Integer.class,
                yearMonth);
        assertThat(nextValue).isEqualTo(2);
    }

    @Test
    void given_existing_monthly_sequence_when_next_key_then_key_is_incremented_atomically() {
        String yearMonth = YearMonth.now().format(MONTH_FORMAT);
        jdbcTemplate.update(
                "INSERT INTO change_monthly_sequence (year_month, next_val) VALUES (?, ?)",
                yearMonth,
                42);

        ChangeKey key = generator.nextKey();

        assertThat(key.value()).isEqualTo("CHG-" + yearMonth + "-0042");
        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_monthly_sequence WHERE year_month = ?",
                Integer.class,
                yearMonth);
        assertThat(nextValue).isEqualTo(43);
    }
}
