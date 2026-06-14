package org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in;

import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
/**
 * Inbound adapter that triggers the publish to outbox use case.
 *
 * @author SAADEN Yassin
 */
public @interface PublishToOutbox {
    Class<? extends IDomainEvent> domainEvent();

    String eventType();
}
