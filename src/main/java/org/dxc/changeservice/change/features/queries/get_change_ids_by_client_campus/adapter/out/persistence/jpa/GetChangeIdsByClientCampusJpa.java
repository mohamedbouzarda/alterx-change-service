package org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.change.domain.valueobjects.CampusId;
import org.dxc.changeservice.change.features.queries.get_change_ids_by_client_campus.application.port.out.IGetChangeIdsByClientCampus;
import org.dxc.changeservice.seedwork.query.pagination.PageQuery;
import org.dxc.changeservice.seedwork.query.pagination.PageResult;
import org.dxc.changeservice.seedwork.query.pagination.SortQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * JPA read adapter for active Change identifiers by client campus.
 */
@Repository
public class GetChangeIdsByClientCampusJpa implements IGetChangeIdsByClientCampus {

    private static final List<SortQuery> APPLIED_SORT = List.of(
            SortQuery.desc("createdAt"),
            SortQuery.asc("id"));

    private final IChangeJpaRepository jpaRepository;

    public GetChangeIdsByClientCampusJpa(IChangeJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResult<UUID> findActiveIdsByClientCampusId(
            CampusId campusId,
            PageQuery pageRequest) {
        Pageable pageable = PageRequest.of(
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                Sort.by(Sort.Order.desc("createdAt"), Sort.Order.asc("id")));
        Page<UUID> page = jpaRepository.findActiveIdsByClientCampusId(
                campusId.value(), pageable);

        return new PageResult<>(
                page.getContent(),
                pageRequest.pageNumber(),
                pageRequest.pageSize(),
                page.getTotalElements(),
                APPLIED_SORT);
    }
}
