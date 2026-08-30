package org.dxc.changeservice.change.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.dxc.changeservice.change.domain.valueobjects.ChangeKey;
import org.dxc.changeservice.change.domain.valueobjects.ChangeLeadId;
import org.dxc.changeservice.change.domain.valueobjects.Title;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.dxc.changeservice.platform.config.AuditingConfig;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("ChangeRepositoryJpa persistence adapter")
@Import({ChangeRepositoryJpa.class, AuditingConfig.class})
class ChangeRepositoryJpaTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ChangeRepositoryJpa repository;

    @Test
    void given_new_change_when_saved_then_entity_is_inserted_and_domain_can_be_loaded_by_id_and_key() {
        Change change = FeatureTestFixtures.draftChange();

        Change saved = repository.save(change);

        assertThat(saved.getId()).isEqualTo(change.getId());
        assertThat(saved.getKey()).isEqualTo(change.getKey());
        assertThat(repository.findById(change.getId())).isPresent();
        assertThat(repository.findByKey(change.getKey())).isPresent();
    }

    @Test
    void given_existing_change_when_saved_then_existing_entity_is_updated() {
        Change change = FeatureTestFixtures.draftChange();
        repository.save(change);
        change.updateTitle(Title.of("Updated payment gateway rollout"));

        Change saved = repository.save(change);

        assertThat(saved.getTitle().value()).isEqualTo("Updated payment gateway rollout");
        assertThat(repository.findById(change.getId()))
                .isPresent()
                .get()
                .extracting(found -> found.getTitle().value())
                .isEqualTo("Updated payment gateway rollout");
    }

    @Test
    @WithMockUser(username = "lead-1")
    void given_existing_change_when_deleted_then_soft_delete_flag_is_persisted_and_repository_lookup_excludes_it() {
        Change change = FeatureTestFixtures.draftChange();
        repository.save(change);

        repository.delete(change.getId());

        var deletion = jdbcTemplate.queryForMap(
                "SELECT is_deleted, deleted_at, deleted_by FROM changes WHERE id = ?",
                change.getId());
        assertThat(deletion.get("is_deleted")).isEqualTo(true);
        assertThat(deletion.get("deleted_at")).isNotNull();
        assertThat(deletion.get("deleted_by")).isEqualTo("lead-1");
        assertThat(repository.findById(change.getId())).isEmpty();
    }

    @Test
    void given_missing_change_when_deleted_then_exception_is_thrown() {
        UUID changeId = UUID.randomUUID();

        assertThatThrownBy(() -> repository.delete(changeId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Change not found");
    }

    @Test
    void given_missing_change_when_find_restorable_by_id_then_empty_optional_is_returned() {
        Optional<Change> restored = repository.findRestorableById(UUID.randomUUID());

        assertThat(restored).isEmpty();
    }

    @Test
    void given_active_change_when_find_restorable_by_id_then_empty_optional_is_returned_and_change_remains_active() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0099", "Active change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));

        Optional<Change> restored = repository.findRestorableById(changeId);

        assertThat(restored).isEmpty();
        Boolean deleted = jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM changes WHERE id = ?",
                Boolean.class,
                changeId);
        assertThat(deleted).isFalse();
    }

    @Test
    void given_soft_deleted_change_when_find_restorable_by_id_then_full_graph_is_loaded() {
        UUID changeId = UUID.randomUUID();
        UUID actionId = UUID.randomUUID();
        UUID attachmentId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-9999", "Deleted change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                12,
                RiskLevel.HIGH,
                true);
        insertAction(actionId, changeId, "Restored action", ActionStatus.DRAFT,
                Instant.parse("2026-05-25T08:10:00Z"));
        insertAttachment(attachmentId, changeId, "restore-plan.pdf",
                Instant.parse("2026-05-25T08:20:00Z"));

        Optional<Change> restored = repository.findRestorableById(changeId);

        assertThat(restored).isPresent();
        assertThat(restored.get().getId()).isEqualTo(changeId);
        assertThat(restored.get().getActions()).hasSize(1);
        assertThat(restored.get().getAttachments()).hasSize(1);
        Boolean deleted = jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM changes WHERE id = ?",
                Boolean.class,
                changeId);
        assertThat(deleted).isTrue();
    }

    @Test
    void given_restored_change_when_save_restored_then_soft_delete_flag_is_cleared() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-9998", "Deleted change", ChangeStatus.CANCELLED,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"),
                Probability.POSSIBLE,
                ImpactLevel.MAJOR,
                12,
                RiskLevel.HIGH,
                true);
        Change change = repository.findRestorableById(changeId).orElseThrow();
        change.restore(ChangeLeadId.of("lead-1"));

        Change restored = repository.saveRestored(change);

        assertThat(restored.getStatus()).isEqualTo(ChangeStatus.CANCELLED);
        Boolean deleted = jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM changes WHERE id = ?",
                Boolean.class,
                changeId);
        assertThat(deleted).isFalse();
    }

    @Test
    void given_change_key_when_exists_by_key_then_database_result_is_returned() {
        UUID changeId = UUID.randomUUID();
        insertChange(changeId, "CHG-202605-0007", "Existing change", ChangeStatus.DRAFT,
                "lead-1", Instant.parse("2026-05-25T08:00:00Z"));

        assertThat(repository.existsByKey(ChangeKey.of("CHG-202605-0007"))).isTrue();
        assertThat(repository.existsByKey(ChangeKey.of("CHG-202605-0008"))).isFalse();
    }
}
