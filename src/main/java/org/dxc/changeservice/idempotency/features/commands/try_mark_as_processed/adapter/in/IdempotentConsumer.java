package org.dxc.changeservice.idempotency.features.commands.try_mark_as_processed.adapter.in;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
/**
 * Inbound adapter that triggers the idempotent consumer use case.
 *
 * @author SAADEN Yassin
 */
public @interface IdempotentConsumer {
    String key();
}
