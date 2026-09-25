package org.dxc.changeservice.change.features.commands.add_actions.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.commands.add_actions.application.port.out.ISequenceActionsKeysGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Outbound adapter that generates sequential ActionKeys in bulk using an atomic PostgreSQL sequence table.
 */
@Component
public class SequenceActionsKeysGeneratorJdbc implements ISequenceActionsKeysGenerator {

    private final JdbcTemplate jdbcTemplate;

    public SequenceActionsKeysGeneratorJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<ActionKey> nextKeys(ChangeKey changeKey, int count) {
        if (count <= 0)
            return List.of();

        Integer startSeq = jdbcTemplate.queryForObject("""
                INSERT INTO change_action_sequence (change_key, next_val)
                VALUES (?, ? + 1)
                ON CONFLICT (change_key) DO UPDATE
                    SET next_val = change_action_sequence.next_val + ?
                RETURNING next_val - ?
                """, Integer.class, changeKey.value(), count, count, count);

        int start = startSeq != null ? startSeq : 1;
        List<ActionKey> keys = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            keys.add(ActionKey.of(String.format("%s-ACT-%02d", changeKey.value(), start + i)));
        }
        return keys;
    }
}
