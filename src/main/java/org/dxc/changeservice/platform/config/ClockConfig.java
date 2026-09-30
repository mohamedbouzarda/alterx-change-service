package org.dxc.changeservice.platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/**
 * Exposes the system UTC clock so application handlers can depend on an injectable time source
 * and be tested deterministically.
 */
@Configuration
public class ClockConfig {

    /**
     * @return the UTC system clock
     */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }
}
