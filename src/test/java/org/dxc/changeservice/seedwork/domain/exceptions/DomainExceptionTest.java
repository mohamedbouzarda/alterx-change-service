package org.dxc.changeservice.seedwork.domain.exceptions;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Domain exception primitives")
class DomainExceptionTest {

    @Test
    void given_domain_exceptions_when_status_is_requested_then_expected_http_status_is_returned() {
        assertThat(new DuplicateEntityException("Entity", "1").getHttpStatus()).isEqualTo(409);
        assertThat(new EntityNotFoundException("Entity", "1").getHttpStatus()).isEqualTo(404);
        assertThat(new IllegalValueObjectStateException("Illegal state").getHttpStatus()).isEqualTo(500);
        assertThat(new InvalidDomainEventException("Invalid event").getHttpStatus()).isEqualTo(422);
        assertThat(new InvalidEntityStateTransitionException("Invalid transition").getHttpStatus()).isEqualTo(409);
        assertThat(new InvalidValueObjectException("Invalid value").getHttpStatus()).isEqualTo(422);
    }
}
