package org.dxc.changeservice.change.features.commands.create_change.adapter.out.keygen;

import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.features.commands.create_change.application.port.out.ISequenceChangeKeyGenerator;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
/**
 * Outbound adapter supporting the sequence change key generator jdbc feature.
 *
 * @author SAADEN Yassin
 */

@Component
public class SequenceChangeKeyGeneratorJdbc implements ISequenceChangeKeyGenerator {

    private static final DateTimeFormatter MONTH_FORMAT = DateTimeFormatter.ofPattern("yyyyMM");
    private final JdbcTemplate jdbcTemplate;
    /**
     * Initializes SequenceChangeKeyGeneratorJdbc with its required collaborators.
     *
     * @param jdbcTemplate jdbc template
     */

    public SequenceChangeKeyGeneratorJdbc(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    /**
     * Generates the next business key for a change.
     *
     * @return result
     */

    @Override
    public ChangeKey nextKey() {
        YearMonth now = YearMonth.now();
        String yearMonth = now.format(MONTH_FORMAT);
        Integer next = jdbcTemplate.queryForObject("""
                INSERT INTO change_monthly_sequence (year_month, next_val)
                VALUES (?, 2)
                ON CONFLICT (year_month) DO UPDATE
                    SET next_val = change_monthly_sequence.next_val + 1
                RETURNING next_val - 1
                """, Integer.class, yearMonth);

        int sequence = next != null ? next : 1;
        String formatted = String.format("CHG-%s-%04d", yearMonth, sequence);
        return ChangeKey.of(formatted);

    }
}