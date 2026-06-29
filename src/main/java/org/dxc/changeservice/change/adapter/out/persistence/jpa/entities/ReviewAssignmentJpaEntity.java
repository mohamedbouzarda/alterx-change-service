package org.dxc.changeservice.change.adapter.out.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.entities.BaseJpaEntity;

import java.time.Instant;
import java.util.UUID;
/**
 * JPA entity mapping for review assignment persistence.
 */

@Entity
@Table(name = "review_assignments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, exclude = {"action"})
public class ReviewAssignmentJpaEntity extends BaseJpaEntity<UUID> {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "action_id", nullable = false, updatable = false)
    private ActionJpaEntity action;

    @Column(name = "team_lead_id", nullable = false, length = 255)
    private String teamLeadId;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    @Column(name = "previous_assignment_id", updatable = false)
    private UUID previousAssignmentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_decision", length = 50)
    private ReviewDecision reviewDecision;

    @Column(name = "reviewed_at")
    private Instant reviewedAt;

    @Column(name = "justification", columnDefinition = "TEXT")
    private String justification;
}
