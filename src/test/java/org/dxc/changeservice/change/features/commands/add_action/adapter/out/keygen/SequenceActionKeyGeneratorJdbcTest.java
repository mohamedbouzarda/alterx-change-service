package org.dxc.changeservice.change.features.commands.add_action.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SequenceActionKeyGeneratorJdbc persistence adapter")
@Import(SequenceActionKeyGeneratorJdbc.class)
class SequenceActionKeyGeneratorJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private SequenceActionKeyGeneratorJdbc generator;

    @Test
    void given_no_existing_action_sequence_when_next_key_then_first_key_is_inserted() {
        ChangeKey changeKey = ChangeKey.of("CHG-202609-0001");

        ActionKey key = generator.nextKey(changeKey);

        assertThat(key.value()).isEqualTo("CHG-202609-0001-ACT-01");
        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_action_sequence WHERE change_key = ?",
                Integer.class,
                changeKey.value());
        assertThat(nextValue).isEqualTo(2);
    }

    @Test
    void given_existing_action_sequence_when_next_key_then_key_is_incremented_atomically() {
        ChangeKey changeKey = ChangeKey.of("CHG-202609-0001");
        jdbcTemplate.update(
                "INSERT INTO change_action_sequence (change_key, next_val) VALUES (?, ?)",
                changeKey.value(),
                5);

        ActionKey key = generator.nextKey(changeKey);

        assertThat(key.value()).isEqualTo("CHG-202609-0001-ACT-05");
        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_action_sequence WHERE change_key = ?",
                Integer.class,
                changeKey.value());
        assertThat(nextValue).isEqualTo(6);
    }
}
