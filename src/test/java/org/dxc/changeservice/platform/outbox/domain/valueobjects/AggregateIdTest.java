package org.dxc.changeservice.platform.outbox.domain.valueobjects;

import org.dxc.changeservice.platform.outbox.domain.policy.DomainConstraints;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.AggregateId;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.platform.outbox.domain.valueobjects.OutboxValueObjectTestFixtures.nullObject;

@DisplayName("AggregateId value object")
class AggregateIdTest {

    @Test
    void given_valid_aggregate_id_when_created_then_value_is_preserved() {
        UUID aggregateUuid = UUID.randomUUID();

        AggregateId<Object> aggregateId = AggregateId.of(aggregateUuid);

        assertThat(aggregateId.value()).isEqualTo(aggregateUuid);
        assertThat(aggregateId).isEqualTo(AggregateId.of(aggregateUuid));
        assertThat(aggregateId).hasSameHashCodeAs(AggregateId.of(aggregateUuid));
    }

    @Test
    void given_invalid_aggregate_id_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> AggregateId.of(nullObject()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.AGGREGATE_ID_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> AggregateId.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.AGGREGATE_ID_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> AggregateId.of("a".repeat(DomainConstraints.MAX_AGGREGATE_ID_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.MAX_AGGREGATE_ID_LENGTH_EXCEEDED_MESSAGE);
    }
}
