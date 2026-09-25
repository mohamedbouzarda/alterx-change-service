package org.dxc.changeservice.change.features.commands.add_action.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ActionKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.commands.add_action.application.port.out.ISequenceActionKeyGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Outbound adapter that generates sequential ActionKeys using a PostgreSQL sequence table.
 */
@Component
public class SequenceActionKeyGeneratorJdbc implements ISequenceActionKeyGenerator {

    private final JdbcTemplate jdbcTemplate;

    public SequenceActionKeyGeneratorJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ActionKey nextKey(ChangeKey changeKey) {
        Integer next = jdbcTemplate.queryForObject("""
                INSERT INTO change_action_sequence (change_key, next_val)
                VALUES (?, 2)
                ON CONFLICT (change_key) DO UPDATE
                    SET next_val = change_action_sequence.next_val + 1
                RETURNING next_val - 1
                """, Integer.class, changeKey.value());

        int sequence = next != null ? next : 1;
        String formatted = String.format("%s-ACT-%02d", changeKey.value(), sequence);
        return ActionKey.of(formatted);
    }
}
