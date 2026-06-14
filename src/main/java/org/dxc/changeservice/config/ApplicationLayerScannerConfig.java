package org.dxc.changeservice.config;

import org.dxc.changeservice.seedwork.application.ports.in.IQueryHandler;
import org.dxc.changeservice.seedwork.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.seedwork.application.ports.in.IVoidCommandHandler;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

/**
 * Registers all application-layer command handlers as Spring beans.
 * <p>
 * Strategy: ASSIGNABLE_TYPE scan finds all concrete classes implementing
 * IReturnCommandHandler or IVoidCommandHandler in the features package.
 * Handlers carry zero Spring annotations — this config is the sole wiring point.
 * <p>
 * useDefaultFilters = false prevents scanning for @Component/@Service in the
 * features package (controllers are already picked up by @SpringBootApplication scan).
 */
/**
 * Configuration for application layer scanner.
 */
@Configuration
@ComponentScan(
        basePackages = "org.dxc.changeservice", // Points to your features folder
        useDefaultFilters = false,
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class,
        includeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, // <-- The Magic!
                classes = {IReturnCommandHandler.class, IVoidCommandHandler.class, IQueryHandler.class}
        )
)
public class ApplicationLayerScannerConfig {
    // This empty class replaces BeansConfig entirely.
}
