package org.dxc.changeservice.change.adapter.out.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.shared.adapter.out.persistence.jpa.entities.BaseJpaEntity;

import java.util.*;
/**
 * JPA entity mapping for action persistence.
 */
@Entity
@Table(name = "actions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, exclude = {"change", "reviewAssignments"})
public class ActionJpaEntity extends BaseJpaEntity<UUID> {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "change_id", nullable = false, updatable = false)
    private ChangeJpaEntity change;

    @Column(name = "action_key", nullable = false, updatable = false, unique = true, length = 30)
    private String actionKey;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "rollback_plan", columnDefinition = "TEXT")
    private String rollbackPlan;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ActionStatus status;

    @Builder.Default
    @OneToMany(
            mappedBy = "action",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("assignedAt ASC")
    private Set<ReviewAssignmentJpaEntity> reviewAssignments = new HashSet<>();
}
