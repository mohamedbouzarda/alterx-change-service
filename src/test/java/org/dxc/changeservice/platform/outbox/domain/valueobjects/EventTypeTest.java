package org.dxc.changeservice.platform.outbox.domain.valueobjects;

import org.dxc.changeservice.platform.outbox.domain.policy.DomainConstraints;
import org.dxc.changeservice.platform.outbox.domain.valueobjects.EventType;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.dxc.changeservice.platform.outbox.domain.valueobjects.OutboxValueObjectTestFixtures.nullString;

@DisplayName("EventType value object")
class EventTypeTest {

    @Test
    void given_valid_event_type_when_created_then_value_is_preserved() {
        EventType eventType = EventType.of("ChangeCreatedEvent");

        assertThat(eventType.value()).isEqualTo("ChangeCreatedEvent");
        assertThat(eventType).isEqualTo(EventType.of("ChangeCreatedEvent"));
        assertThat(eventType).hasSameHashCodeAs(EventType.of("ChangeCreatedEvent"));
    }

    @Test
    void given_invalid_event_type_when_created_then_invalid_value_object_exception_is_thrown() {
        assertThatThrownBy(() -> EventType.of(nullString()))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.EVENT_TYPE_NOT_NULL_MESSAGE);
        assertThatThrownBy(() -> EventType.of(" "))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.EVENT_TYPE_NOT_BLANK_MESSAGE);
        assertThatThrownBy(() -> EventType.of("a".repeat(DomainConstraints.MAX_EVENT_TYPE_LENGTH + 1)))
                .isInstanceOf(InvalidValueObjectException.class)
                .hasMessage(DomainConstraints.MAX_EVENT_TYPE_LENGTH_EXCEEDED_MESSAGE);
    }
}
