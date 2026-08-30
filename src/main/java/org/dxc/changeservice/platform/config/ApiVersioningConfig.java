package org.dxc.changeservice.platform.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Arrays;
import java.util.function.Predicate;

/**
 * Applies the {@value #API_V1_PREFIX} prefix to feature controllers that have not explicitly declared
 * an API path. Controllers with an explicit {@code /api/...} mapping retain their declared path, which
 * prevents accidental double-prefixing during incremental API versioning.
 */
@Configuration
public class ApiVersioningConfig implements WebMvcConfigurer {
    /** API v1 path prefix applied to versioned controllers. */
    public static final String API_V1_PREFIX = "/api/v1";
    /**
     * Registers the API version prefix for feature controllers that do not declare one explicitly.
     *
     * @param configurer the MVC path-matching configuration to customize
     */
    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix(API_V1_PREFIX, v1ControllerWithoutExplicitApiPrefix());
    }

    private Predicate<Class<?>> v1ControllerWithoutExplicitApiPrefix() {
        return HandlerTypePredicate.forBasePackage("org.dxc.changeservice.change.features")
                .and(controllerType -> !hasExplicitApiPrefix(controllerType));
    }

    private boolean hasExplicitApiPrefix(Class<?> controllerType) {
        RequestMapping requestMapping = AnnotatedElementUtils.findMergedAnnotation(controllerType, RequestMapping.class);
        if (requestMapping == null) {
            return false;
        }
        return Arrays.stream(requestMapping.path()).anyMatch(this::isExplicitApiPath)
                || Arrays.stream(requestMapping.value()).anyMatch(this::isExplicitApiPath);
    }

    private boolean isExplicitApiPath(String path) {
        return path.equals("/api") || path.startsWith("/api/");
    }
}
