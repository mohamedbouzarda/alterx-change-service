package org.dxc.changeservice.platform.outbox.domain.valueobjects;

import org.dxc.changeservice.platform.outbox.domain.policy.DomainConstraints;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.OccurredOn;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.platform.outbox.domain.valueobjects.OutboxValueObjectTestFixtures.nullInstant;

@DisplayName("OccurredOn value object")
class OccurredOnTest {

    @Test
    void given_valid_timestamp_when_created_then_value_is_preserved() {
        Instant occurredAt = Instant.parse("2026-05-25T08:00:00Z");

        OccurredOn occurredOn = OccurredOn.of(occurredAt);

        assertThat(occurredOn.value()).isEqualTo(occurredAt);
        assertThat(occurredOn).isEqualTo(OccurredOn.of(occurredAt));
        assertThat(occurredOn).hasSameHashCodeAs(OccurredOn.of(occurredAt));
    }

    @Test
    void given_null_timestamp_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> OccurredOn.of(nullInstant()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.OCCURRED_ON_NOT_NULL_MESSAGE);
    }
}
