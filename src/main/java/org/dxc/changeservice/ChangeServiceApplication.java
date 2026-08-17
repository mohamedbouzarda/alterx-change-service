package org.dxc.changeservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bootstraps Change Service with Feign clients, JPA auditing, and scheduled operational jobs enabled.
 */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableFeignClients(basePackages = "org.dxc.changeservice.change.adapter.out.client")
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableScheduling
public class ChangeServiceApplication {
    /**
     * Starts the Change Service application.
     *
     * @param args command-line arguments passed to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(ChangeServiceApplication.class, args);
    }
}
