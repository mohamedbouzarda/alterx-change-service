package org.dxc.changeservice.outbox.features.queries.get_unpublished_events.adapter.out.persistence.jpa;

import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.mapper.OutboxEventMapper;
import org.dxc.changeservice.outbox.adapter.out.persistence.jpa.repository.IOutboxJpaRepository;
import org.dxc.changeservice.outbox.domain.entities.OutboxEvent;
import org.dxc.changeservice.outbox.features.queries.get_unpublished_events.application.port.out.IFindUnpublishedEvents;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;

import java.util.List;
/**
 * Outbound adapter supporting the find unpublished events feature.
 *
 * @author SAADEN Yassin
 */

@Repository
public class FindUnpublishedEventsJpa implements IFindUnpublishedEvents {

    private final IOutboxJpaRepository jpaRepository;
    /**
     * Initializes FindUnpublishedEventsJpa with its required collaborators.
     *
     * @param jpaRepository jpa repository
     */

    public FindUnpublishedEventsJpa(IOutboxJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    /**
     * Finds unpublished outbox events up to the requested limit.
     *
     * @param limit limit
     * @return result
     */

    @Override
    public List<OutboxEvent> findUnpublished(int limit) {
        return jpaRepository.findUnpublished(PageRequest.of(0, limit))
                .stream()
                .map(OutboxEventMapper::toDomain)
                .toList();
    }
}
