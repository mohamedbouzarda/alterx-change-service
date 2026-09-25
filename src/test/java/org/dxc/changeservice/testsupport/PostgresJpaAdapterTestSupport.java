package org.dxc.changeservice.testsupport;

import org.dxc.changeservice.change.domain.enums.ActionStatus;
import org.dxc.changeservice.change.domain.enums.ChangeStatus;
import org.dxc.changeservice.change.domain.enums.ImpactLevel;
import org.dxc.changeservice.change.domain.enums.Probability;
import org.dxc.changeservice.change.domain.enums.ReviewDecision;
import org.dxc.changeservice.change.domain.enums.RiskLevel;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@ContextConfiguration(classes = PostgresJpaAdapterTestSupport.JpaAdapterTestConfiguration.class)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public abstract class PostgresJpaAdapterTestSupport {

    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        postgres.start();
    }

    @Autowired
    protected JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void registerPostgresProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @EntityScan(basePackages = {
            "org.dxc.changeservice.change.adapter.out.persistence.jpa.entities",
            "org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.entities"
    })
    @EnableJpaRepositories(basePackages = {
            "org.dxc.changeservice.change.adapter.out.persistence.jpa.repositories",
            "org.dxc.changeservice.platform.outbox.adapter.out.persistence.jpa.repository"
    })
    static class JpaAdapterTestConfiguration {
    }

    @BeforeEach
    void cleanDatabase() {
        jdbcTemplate.execute("""
                TRUNCATE TABLE
                    review_assignments,
                    attachments,
                    actions,
                    changes,
                    change_monthly_sequence,
                    outbox_events,
                    processed_messages,
                    shedlock
                  RESTART IDENTITY CASCADE
                  """);
    }

    protected void insertChange(UUID id,
                                String changeKey,
                                String title,
                                ChangeStatus status,
                                String changeLeadId,
                                Instant createdAt) {
        insertChange(id, changeKey, title, status, changeLeadId, createdAt,
                Probability.POSSIBLE, ImpactLevel.MAJOR, 12, RiskLevel.HIGH, false);
    }

    protected void insertChange(UUID id,
                                String changeKey,
                                String title,
                                ChangeStatus status,
                                String changeLeadId,
                                Instant createdAt,
                                Probability probability,
                                ImpactLevel impactLevel,
                                int riskScore,
                                RiskLevel riskLevel,
                                boolean deleted) {
        jdbcTemplate.update("""
                        INSERT INTO changes (
                            id, version, created_at, is_deleted, change_key, title, description,
                            status, probability, impact_level, risk_score, risk_level,
                            change_lead_id, client_campus_id, owner_campus_id
                        )
                        VALUES (?, 0, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'campus-1', 'owner-campus-1')
                """,
                id,
                timestamp(createdAt),
                deleted,
                changeKey,
                title,
                "Description for " + title,
                status.name(),
                probability.name(),
                impactLevel.name(),
                riskScore,
                riskLevel.name(),
                changeLeadId);
    }

    protected void insertAction(UUID id,
                                UUID changeId,
                                String title,
                                ActionStatus status,
                                Instant createdAt) {
        String actionKey = null;
        try {
            String changeKey = jdbcTemplate.queryForObject(
                    "SELECT change_key FROM changes WHERE id = ?", String.class, changeId);
            Integer count = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM actions WHERE change_id = ?", Integer.class, changeId);
            actionKey = String.format("%s-ACT-%02d", changeKey, ((count != null ? count : 0) + 1));
        } catch (Exception ignored) {
        }
        if (actionKey == null) {
            actionKey = String.format("CHG-202605-0001-ACT-%02d", Math.abs(id.hashCode() % 100000) % 90 + 10);
        }
        insertAction(id, changeId, actionKey, title, status, createdAt);
    }

    protected void insertAction(UUID id,
                                UUID changeId,
                                String actionKey,
                                String title,
                                ActionStatus status,
                                Instant createdAt) {
        jdbcTemplate.update("""
                        INSERT INTO actions (
                            id, action_key, version, created_at, is_deleted, change_id, title,
                            description, rollback_plan, status
                        )
                        VALUES (?, ?, 0, ?, false, ?, ?, ?, ?, ?)
                """,
                id,
                actionKey,
                timestamp(createdAt),
                changeId,
                title,
                "Description for " + title,
                "Rollback " + title,
                status.name());
    }

    protected void insertAttachment(UUID id, UUID changeId, String name, Instant createdAt) {
        jdbcTemplate.update("""
                        INSERT INTO attachments (
                            id, version, created_at, is_deleted, change_id, name, extension, storage_path
                        )
                        VALUES (?, 0, ?, false, ?, ?, 'pdf', ?)
                """,
                id,
                timestamp(createdAt),
                changeId,
                name,
                "changes/" + name);
    }

    protected void insertReviewAssignment(UUID id,
                                          UUID actionId,
                                          String teamLeadId,
                                          Instant assignedAt,
                                          ReviewDecision reviewDecision,
                                          Instant reviewedAt) {
        insertReviewAssignment(id, actionId, teamLeadId, assignedAt, null,
                reviewDecision, reviewedAt);
    }

    protected void insertReviewAssignment(UUID id,
                                          UUID actionId,
                                          String teamLeadId,
                                          Instant assignedAt,
                                          UUID previousAssignmentId,
                                          ReviewDecision reviewDecision,
                                          Instant reviewedAt) {
        jdbcTemplate.update("""
                        INSERT INTO review_assignments (
                            id, version, created_at, is_deleted, action_id, team_lead_id,
                            assigned_at, previous_assignment_id, review_decision, reviewed_at, justification
                        )
                        VALUES (?, 0, ?, false, ?, ?, ?, ?, ?, ?, ?)
                """,
                id,
                timestamp(assignedAt),
                actionId,
                teamLeadId,
                timestamp(assignedAt),
                previousAssignmentId,
                reviewDecision == null ? null : reviewDecision.name(),
                timestamp(reviewedAt),
                reviewDecision == null ? null : "Decision justification");
    }

    private Timestamp timestamp(Instant instant) {
        return instant == null ? null : Timestamp.from(instant);
    }
}
