package org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;
import java.time.Instant;
/**
 * JPA entity mapping for base persistence.
 */

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder // <-- Fix #1: Use SuperBuilder for inheritance
@MappedSuperclass // <-- Fix #2: CRITICAL! Tells Hibernate to inherit these fields
@EntityListeners(AuditingEntityListener.class) // <-- Required if using @CreatedDate
public abstract class BaseJpaEntity<ID> implements Serializable {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private ID id;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;

    @CreatedBy
    @Column(name = "created_by", updatable = false)
    private String createdBy;

    @LastModifiedBy
    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "deleted_by")
    private String deletedBy;

    @Column(name = "is_deleted", nullable = false)
    @Builder.Default
    private boolean isDeleted = false;

}