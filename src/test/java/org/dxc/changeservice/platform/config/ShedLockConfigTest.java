package org.dxc.changeservice.platform.config;

import net.javacrumbs.shedlock.core.LockProvider;
import org.dxc.changeservice.platform.config.ShedLockConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@DisplayName("ShedLockConfig")
class ShedLockConfigTest {

    @Test
    void given_shed_lock_config_when_lock_provider_is_created_then_jdbc_lock_provider_is_returned() {
        DataSource dataSource = mock(DataSource.class);

        LockProvider lockProvider = new ShedLockConfig().lockProvider(dataSource);

        assertThat(lockProvider).isNotNull();
    }
}
