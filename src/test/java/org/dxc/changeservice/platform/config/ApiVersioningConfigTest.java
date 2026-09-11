package org.dxc.changeservice.platform.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;

import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("ApiVersioningConfig platform configuration")
class ApiVersioningConfigTest {

    @Test
    @SuppressWarnings("unchecked")
    void given_configurer_when_configure_path_match_then_v1_prefix_is_registered_with_expected_predicate_rules() throws Exception {
        ApiVersioningConfig config = new ApiVersioningConfig();
        PathMatchConfigurer pathMatchConfigurer = mock(PathMatchConfigurer.class);

        config.configurePathMatch(pathMatchConfigurer);

        ArgumentCaptor<Predicate<Class<?>>> predicateCaptor = ArgumentCaptor.forClass(Predicate.class);
        verify(pathMatchConfigurer).addPathPrefix(eq("/api/v1"), predicateCaptor.capture());

        Predicate<Class<?>> predicate = predicateCaptor.getValue();
        assertThat(predicate).isNotNull();

        // 1. Feature controller in change.features package without explicit /api prefix -> true
        Class<?> featureController = Class.forName(
                "org.dxc.changeservice.change.features.commands.create_change.adapter.in.web.CreateChangeController"
        );
        assertThat(predicate.test(featureController)).isTrue();

        // 2. Controller outside change.features package -> false
        assertThat(predicate.test(NonFeatureController.class)).isFalse();

        // 3. Controller with explicit /api/v2 prefix -> false
        assertThat(predicate.test(ExplicitV2Controller.class)).isFalse();

        // 4. Controller with explicit /api path -> false
        assertThat(predicate.test(ExplicitApiController.class)).isFalse();
    }

    @RestController
    @RequestMapping("/non-feature")
    static class NonFeatureController {}

    @RestController
    @RequestMapping("/api/v2/resource")
    static class ExplicitV2Controller {}

    @RestController
    @RequestMapping("/api")
    static class ExplicitApiController {}
}
