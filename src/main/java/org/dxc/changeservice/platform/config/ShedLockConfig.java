package org.dxc.changeservice.platform.config;

import net.javacrumbs.shedlock.core.LockProvider;
import net.javacrumbs.shedlock.provider.jdbctemplate.JdbcTemplateLockProvider;
import net.javacrumbs.shedlock.spring.annotation.EnableSchedulerLock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

/**
 * ShedLock configuration.
 * <p>
 * WHY THIS IS NEEDED:
 * When Change Service is scaled horizontally (3 pods in Kubernetes),
 * ALL 3 pods run @Scheduled methods. Without ShedLock:
 *   - ActionReviewTimeoutJob runs 3 times → same assignment auto-rejected 3 times
 *   - KafkaOutboxPublisher runs 3 times → same event sent to Kafka 3 times
 *     → Notification Service sends 3 emails to the same person
 * <p>
 * ShedLock writes a row to the shedlock table before running a job.
 * The other pods see the lock and skip their execution.
 * Only ONE pod runs any given scheduled job at any given time.
 * <p>
 * The shedlock table must exist (created by V2__infrastructure_schema.sql Flyway migration).
 */
@Configuration
@EnableSchedulerLock(defaultLockAtMostFor = "PT30S")
public class ShedLockConfig {

    /**
     * Creates a JDBC-backed lock provider using the same database clock as the application.
     *
     * @param dataSource application data source used by ShedLock
     * @return configured lock provider
     */
    @Bean
    public LockProvider lockProvider(DataSource dataSource) {
        return new JdbcTemplateLockProvider(
                JdbcTemplateLockProvider.Configuration.builder()
                        .withJdbcTemplate(new JdbcTemplate(dataSource))
                        .usingDbTime()
                        .build()
        );
    }

}
