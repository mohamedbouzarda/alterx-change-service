package org.dxc.changeservice.platform.outbox.domain.valueobjects;

import org.dxc.changeservice.platform.outbox.domain.policy.DomainConstraints;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.Payload;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.platform.outbox.domain.valueobjects.OutboxValueObjectTestFixtures.nullString;

@DisplayName("Payload value object")
class PayloadTest {

    @Test
    void given_valid_payload_when_created_then_value_is_preserved() {
        Payload payload = Payload.of("{\"event\":\"created\"}");

        assertThat(payload.value()).isEqualTo("{\"event\":\"created\"}");
        assertThat(payload).isEqualTo(Payload.of("{\"event\":\"created\"}"));
        assertThat(payload).hasSameHashCodeAs(Payload.of("{\"event\":\"created\"}"));
    }

    @Test
    void given_invalid_payload_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> Payload.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.PAYLOAD_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> Payload.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.PAYLOAD_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> Payload.of("a".repeat(DomainConstraints.MAX_PAYLOAD_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.MAX_PAYLOAD_LENGTH_EXCEEDED_MESSAGE);
    }
}
