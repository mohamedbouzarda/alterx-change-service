package org.dxc.changeservice.change.adapter.out.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.entities.BaseJpaEntity;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.Instant;
import java.util.*;
/**
 * JPA entity mapping for change persistence.
 */

@Entity
@Table(name = "changes")
@SQLDelete(sql = "UPDATE changes SET is_deleted = true, deleted_at = CURRENT_TIMESTAMP WHERE id = ? AND version = ?")
@SQLRestriction("is_deleted = false")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, exclude = {"actions", "attachments"})
public class ChangeJpaEntity extends BaseJpaEntity<UUID> {
    @Column(name = "change_key", nullable = false, updatable = false, unique = true, length = 20)
    private String changeKey;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 50)
    private ChangeStatus status;

    @Enumerated(EnumType.STRING)
    @Column(name = "probability", nullable = false, length = 50)
    private Probability probability;

    @Enumerated(EnumType.STRING)
    @Column(name = "impact_level", nullable = false, length = 50)
    private ImpactLevel impactLevel;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 50)
    private RiskLevel riskLevel;

    @Column(name = "change_lead_id", nullable = false, length = 255)
    private String changeLeadId;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Builder.Default // Prevents the list from being null if omitted in the builder
    @OneToMany(
            mappedBy = "change",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    @OrderBy("createdAt ASC")
    private Set<ActionJpaEntity> actions = new HashSet<>();

    @Builder.Default // Prevents the list from being null if omitted in the builder
    @OneToMany(
            mappedBy = "change",
            cascade = CascadeType.ALL,
            orphanRemoval = true,
            fetch = FetchType.LAZY)
    private Set<AttachmentJpaEntity> attachments = new HashSet<>();

}