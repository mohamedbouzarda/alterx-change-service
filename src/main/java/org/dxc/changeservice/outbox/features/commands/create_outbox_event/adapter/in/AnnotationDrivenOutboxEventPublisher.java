package org.dxc.changeservice.outbox.features.commands.create_outbox_event.adapter.in;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.dxc.changeservice.seedwork.application.ports.out.IEventPublisher;
import org.dxc.changeservice.seedwork.domain.events.IDomainEvent;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.CreateOutboxEventCommand;
import org.dxc.changeservice.outbox.features.commands.create_outbox_event.application.port.in.ICreateOutboxEventHandler;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.BeanCreationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.ClassPathScanningCandidateComponentProvider;
import org.springframework.context.annotation.Primary;
import org.springframework.core.type.filter.AnnotationTypeFilter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/**
 * Inbound adapter that triggers the annotation driven outbox event publisher use case.
 *
 * @author SAADEN Yassin
 */

@Primary
@Component
public class AnnotationDrivenOutboxEventPublisher implements IEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(AnnotationDrivenOutboxEventPublisher.class);
    private static final String FACTORY_METHOD_NAME = "fromDomainEvent";

    private final ICreateOutboxEventHandler createOutboxEventHandler;
    private final ObjectMapper objectMapper;
    private final Map<Class<? extends IDomainEvent>, OutboxMapping> mappings;
    /**
     * Initializes AnnotationDrivenOutboxEventPublisher with its required collaborators.
     *
     * @param createOutboxEventHandler create outbox event handler
     * @param objectMapper object mapper
     */

    public AnnotationDrivenOutboxEventPublisher(
            ICreateOutboxEventHandler createOutboxEventHandler,
            ObjectMapper objectMapper,
    /**
     * Publishes the given domain events through the outbox pipeline.
     *
     * @param events events
     */
            @Value("${change-service.outbox.integration-event-base-package:org.dxc.changeservice.change.features}") String basePackage
    ) {
        this.createOutboxEventHandler = createOutboxEventHandler;
        this.objectMapper = objectMapper;
        this.mappings = scanMappings(basePackage);
        log.info("Registered {} outbox integration event mapping(s)", mappings.size());
    }
    /**
     * Publishes the pending domain events through the outbox pipeline.
     *
     * @param events events
     */

    @Override
    @Transactional
    public void publishAll(List<IDomainEvent> events) {
        for (IDomainEvent domainEvent : events) {
            Optional<OutboxMapping> mapping = findMapping(domainEvent);
            if (mapping.isEmpty()) {
                log.debug("Skipping domain-only event [{}]", domainEvent.getClass().getSimpleName());
                continue;
            }

            OutboxMapping outboxMapping = mapping.get();
            Object integrationEvent = outboxMapping.toIntegrationEvent(domainEvent);
            writeToOutbox(domainEvent, integrationEvent, outboxMapping);
        }
    }

    private void writeToOutbox(IDomainEvent domainEvent, Object integrationEvent, OutboxMapping mapping) {
        try {
            String payload = objectMapper.writeValueAsString(integrationEvent);

            createOutboxEventHandler.handle(new CreateOutboxEventCommand(
                    domainEvent.getEventId(),
                    mapping.eventType(),
                    domainEvent.getAggregateRootId(),
                    payload,
                    domainEvent.getOccurredOn()
            ));

            log.debug("Wrote integration event [{}] to outbox for aggregateId={}",
                    mapping.eventType(), domainEvent.getAggregateRootId());
        } catch (Exception e) {
            throw new IllegalStateException("Outbox write failed; rolling back transaction", e);
        }
    }

    private Optional<OutboxMapping> findMapping(IDomainEvent domainEvent) {
        OutboxMapping exactMapping = mappings.get(domainEvent.getClass());
        if (exactMapping != null) {
            return Optional.of(exactMapping);
        }

        return mappings.entrySet().stream()
                .filter(entry -> entry.getKey().isAssignableFrom(domainEvent.getClass()))
                .map(Map.Entry::getValue)
                .findFirst()
                .or(Optional::empty);
    }

    private Map<Class<? extends IDomainEvent>, OutboxMapping> scanMappings(String basePackage) {
        ClassPathScanningCandidateComponentProvider scanner =
                new ClassPathScanningCandidateComponentProvider(false);
        scanner.addIncludeFilter(new AnnotationTypeFilter(PublishToOutbox.class));

        Map<Class<? extends IDomainEvent>, OutboxMapping> discoveredMappings = new HashMap<>();
        for (var beanDefinition : scanner.findCandidateComponents(basePackage)) {
            String className = beanDefinition.getBeanClassName();
            if (className == null) {
                continue;
            }
            registerMapping(className, discoveredMappings);
        }
        return Map.copyOf(discoveredMappings);
    }

    private void registerMapping(
            String integrationEventClassName,
            Map<Class<? extends IDomainEvent>, OutboxMapping> discoveredMappings
    ) {
        try {
            Class<?> integrationEventClass = Class.forName(integrationEventClassName);
            PublishToOutbox annotation = integrationEventClass.getAnnotation(PublishToOutbox.class);
            Class<? extends IDomainEvent> domainEventClass = annotation.domainEvent();
            String eventType = annotation.eventType();
            if (eventType.isBlank()) {
                throw new BeanCreationException(integrationEventClassName,
                        "eventType must not be blank");
            }
            Method factoryMethod = integrationEventClass.getMethod(FACTORY_METHOD_NAME, domainEventClass);

            if (!Modifier.isStatic(factoryMethod.getModifiers())) {
                throw new BeanCreationException(integrationEventClassName,
                        "fromDomainEvent method must be static");
            }

            OutboxMapping previous = discoveredMappings.put(
                    domainEventClass,
                    new OutboxMapping(domainEventClass, integrationEventClass, factoryMethod, eventType)
            );
            if (previous != null) {
                throw new BeanCreationException(integrationEventClassName,
                        "Duplicate @PublishToOutbox mapping for " + domainEventClass.getName());
            }
        } catch (ReflectiveOperationException e) {
            throw new BeanCreationException(integrationEventClassName,
                    "Invalid @PublishToOutbox mapping. Expected static fromDomainEvent(domainEvent).", e);
        }
    }

    private record OutboxMapping(
            Class<? extends IDomainEvent> domainEventClass,
            Class<?> integrationEventClass,
            Method factoryMethod,
            String eventType
    ) {
        Object toIntegrationEvent(IDomainEvent domainEvent) {
            try {
                return factoryMethod.invoke(null, domainEventClass.cast(domainEvent));
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("Cannot access outbox mapper for "
                        + integrationEventClass.getName(), e);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException("Outbox mapper failed for "
                        + integrationEventClass.getName(), e.getCause());
            }
        }
    }
}
