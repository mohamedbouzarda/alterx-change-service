package org.dxc.changeservice.change.adapter.out.persistence.jpa;

import org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories.IChangeJpaRepository;
import org.dxc.changeservice.platform.config.AuditingConfig;
import org.dxc.changeservice.change.domain.entities.Change;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.features.FeatureTestFixtures;
import org.dxc.changeservice.testsupport.PostgresJpaAdapterTestSupport;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@DisplayName("ChangeRepositoryJpa transaction behavior")
@Import({ChangeRepositoryJpa.class, AuditingConfig.class})
class ChangeRepositoryJpaTransactionTest extends PostgresJpaAdapterTestSupport {

    @Autowired
    private ChangeRepositoryJpa repository;

    @MockitoBean
    private IChangeJpaRepository jpaRepository;

    @Test
    void given_save_restored_jpa_save_fails_when_transaction_rolls_back_then_soft_delete_flag_remains_true() {
        Change change = FeatureTestFixtures.draftChange();
        insertChange(change.getId(), change.getKey().value(), change.getTitle().value(), ChangeStatus.CANCELLED,
                change.getChangeLeadId().value(), Instant.parse("2026-05-25T08:00:00Z"),
                change.getProbability(), change.getImpactLevel(),
                change.getRiskAssessment().score(), change.getRiskAssessment().level(), true);
        when(jpaRepository.findById(change.getId()))
                .thenThrow(new RuntimeException("jpa save path failed"));

        assertThatThrownBy(() -> repository.saveRestored(change))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("jpa save path failed");

        Boolean deleted = jdbcTemplate.queryForObject(
                "SELECT is_deleted FROM changes WHERE id = ?",
                Boolean.class,
                change.getId());
        assertThat(deleted).isTrue();
    }
}
