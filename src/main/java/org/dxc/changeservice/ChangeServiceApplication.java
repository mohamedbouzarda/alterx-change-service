package org.dxc.changeservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;
/**
 * Contract for change service application.
 */
@SpringBootApplication(nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class)
@EnableFeignClients(basePackages = "org.dxc.changeservice.change.adapter.out.client")
@EnableJpaAuditing(auditorAwareRef = "auditorAware")
@EnableScheduling
public class ChangeServiceApplication {
    /**
     * Starts the Change Service application.
     *
     * @param args args value
     */

    public static void main(String[] args) {
        SpringApplication.run(ChangeServiceApplication.class, args);
    }

}
