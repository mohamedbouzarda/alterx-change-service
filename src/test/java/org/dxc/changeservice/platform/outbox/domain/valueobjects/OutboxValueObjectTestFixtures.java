package org.dxc.changeservice.platform.outbox.domain.valueobjects;

import java.time.Instant;
import java.util.Collections;

final class OutboxValueObjectTestFixtures {

    private OutboxValueObjectTestFixtures() {
    }

    static Object nullObject() {
        return Collections.emptyMap().get("missing");
    }

    static String nullString() {
        return Collections.<String, String>emptyMap().get("missing");
    }

    static Instant nullInstant() {
        return Collections.<String, Instant>emptyMap().get("missing");
    }
}
