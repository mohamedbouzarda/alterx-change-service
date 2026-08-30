package org.dxc.changeservice.platform.idempotency.features.commands.try_mark_as_processed.adapter.in;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
/**
 * Inbound adapter that triggers the idempotent consumer use case.
 *
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface IdempotentConsumer {
    String key();
}
