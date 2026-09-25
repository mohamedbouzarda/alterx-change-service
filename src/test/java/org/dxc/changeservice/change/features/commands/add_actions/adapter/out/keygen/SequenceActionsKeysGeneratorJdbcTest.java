package org.dxc.changeservice.change.features.commands.add_actions.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.testsupport.PostgresJdbcAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SequenceActionsKeysGeneratorJdbc persistence adapter")
@Import(SequenceActionsKeysGeneratorJdbc.class)
class SequenceActionsKeysGeneratorJdbcTest extends PostgresJdbcAdapterTestSupport {

    @Autowired
    private SequenceActionsKeysGeneratorJdbc generator;

    @Test
    void given_no_existing_sequence_when_next_keys_requested_then_keys_are_generated_and_sequence_updated() {
        ChangeKey changeKey = ChangeKey.of("CHG-202609-0002");

        List<ActionKey> keys = generator.nextKeys(changeKey, 3);

        assertThat(keys).hasSize(3);
        assertThat(keys.get(0).value()).isEqualTo("CHG-202609-0002-ACT-01");
        assertThat(keys.get(1).value()).isEqualTo("CHG-202609-0002-ACT-02");
        assertThat(keys.get(2).value()).isEqualTo("CHG-202609-0002-ACT-03");

        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_action_sequence WHERE change_key = ?",
                Integer.class,
                changeKey.value());
        assertThat(nextValue).isEqualTo(4);
    }

    @Test
    void given_existing_sequence_when_next_keys_requested_then_keys_are_incremented_atomically() {
        ChangeKey changeKey = ChangeKey.of("CHG-202609-0002");
        jdbcTemplate.update(
                "INSERT INTO change_action_sequence (change_key, next_val) VALUES (?, ?)",
                changeKey.value(),
                10);

        List<ActionKey> keys = generator.nextKeys(changeKey, 2);

        assertThat(keys).hasSize(2);
        assertThat(keys.get(0).value()).isEqualTo("CHG-202609-0002-ACT-10");
        assertThat(keys.get(1).value()).isEqualTo("CHG-202609-0002-ACT-11");

        Integer nextValue = jdbcTemplate.queryForObject(
                "SELECT next_val FROM change_action_sequence WHERE change_key = ?",
                Integer.class,
                changeKey.value());
        assertThat(nextValue).isEqualTo(12);
    }

    @Test
    void given_zero_or_negative_count_when_next_keys_requested_then_empty_list_returned() {
        ChangeKey changeKey = ChangeKey.of("CHG-202609-0002");

        List<ActionKey> keys = generator.nextKeys(changeKey, 0);

        assertThat(keys).isEmpty();
    }
}
