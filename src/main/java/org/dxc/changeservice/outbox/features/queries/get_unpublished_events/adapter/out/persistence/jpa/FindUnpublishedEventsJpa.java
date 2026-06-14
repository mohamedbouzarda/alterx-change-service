package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.adapter.out.persistence.jpa;

import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.mapper.OutboxEventMapper;
import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.repository.IOutboxJpaRepository;
import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.out.IFindUnpublishedEvents;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
/**
 * Outbound adapter supporting the find unpublished events feature.
 *
 * @author SAADEN Yassin
 */
public class FindUnpublishedEventsJpa implements IFindUnpublishedEvents {

    private final IOutboxJpaRepository jpaRepository;

    public FindUnpublishedEventsJpa(IOutboxJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public List<OutboxEvent> findUnpublished(int limit) {
        return jpaRepository.findUnpublished(PageRequest.of(0, limit))
                .stream()
                .map(OutboxEventMapper::toDomain)
                .toList();
    }
}
