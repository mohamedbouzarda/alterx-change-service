package org.dxc.changeservice.platform.config;

import org.dxc.changeservice.shared.application.ports.in.IReturnQueryHandler;
import org.dxc.changeservice.shared.application.ports.in.IReturnCommandHandler;
import org.dxc.changeservice.shared.application.ports.in.IVoidCommandHandler;
import org.dxc.changeservice.shared.application.ports.in.IVoidQueryHandler;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.FullyQualifiedAnnotationBeanNameGenerator;

/**
 * Registers framework-free application command and query handlers as Spring beans.
 *
 * <p>Feature handlers intentionally carry no Spring annotations to preserve the dependency
 * rule. This configuration scans for concrete implementations of the application handler
 * interfaces while default component scanning continues to register outer-layer adapters.</p>
 */
@Configuration
@ComponentScan(
        basePackages = "org.dxc.changeservice",
        useDefaultFilters = false,
        nameGenerator = FullyQualifiedAnnotationBeanNameGenerator.class,
        includeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE, 
                classes = {IReturnCommandHandler.class, IVoidCommandHandler.class, IReturnQueryHandler.class, IVoidQueryHandler.class}
        )
)
public class ApplicationLayerScannerConfig {
}
