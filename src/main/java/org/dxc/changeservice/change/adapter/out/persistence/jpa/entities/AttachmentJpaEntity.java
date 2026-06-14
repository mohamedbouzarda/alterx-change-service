package org.dxc.changeservice.change.adapter.out.persistence.jpa.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.dxc.changeservice.seedwork.adapter.out.persistence.jpa.entities.BaseJpaEntity;

import java.util.UUID;
/**
 * JPA entity mapping for attachment persistence.
 */

@Entity
@Table(name = "attachments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true, exclude = {"change"})
public class AttachmentJpaEntity extends BaseJpaEntity<UUID> {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "change_id", nullable = false, updatable = false)
    private ChangeJpaEntity change;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "extension", nullable = false, length = 10)
    private String extension;

    @Column(name = "storage_path", nullable = false, columnDefinition = "TEXT")
    private String storagePath;

}
