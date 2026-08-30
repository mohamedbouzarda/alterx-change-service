package org.dxc.changeservice.change.features.versioning.adapter.in.web;

import org.dxc.changeservice.platform.config.ApiVersioningConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@DisplayName("ApiVersioningConfig")
@WebMvcTest(
        controllers = {
                ApiVersioningConfigTest.LegacyV1Controller.class,
                ApiVersioningConfigTest.ExplicitV2Controller.class
        },
        useDefaultFilters = false
)
@AutoConfigureMockMvc(addFilters = false)
@Import({
        ApiVersioningConfig.class,
        ApiVersioningConfigTest.LegacyV1Controller.class,
        ApiVersioningConfigTest.ExplicitV2Controller.class
})
class ApiVersioningConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    @SuppressWarnings("unused")
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockitoBean(name = "auditorAware")
    @SuppressWarnings("unused")
    private AuditorAware<String> auditorAware;

    @Test
    void given_controller_without_explicit_api_prefix_when_called_then_api_v1_prefix_is_applied() throws Exception {
        mockMvc.perform(get("/api/v1/versioning-smoke-test"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/versioning-smoke-test"))
                .andExpect(status().isNotFound());
    }

    @Test
    void given_future_controller_with_explicit_api_v2_prefix_when_called_then_api_v1_prefix_is_not_added() throws Exception {
        mockMvc.perform(get("/api/v2/versioning-smoke-test"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/api/v2/versioning-smoke-test"))
                .andExpect(status().isNotFound());
    }

    @RestController
    @RequestMapping("/versioning-smoke-test")
    public static class LegacyV1Controller {

        @GetMapping
        public ResponseEntity<Void> get() {
            return ResponseEntity.ok().build();
        }
    }

    @RestController
    @RequestMapping("/api/v2/versioning-smoke-test")
    public static class ExplicitV2Controller {

        @GetMapping
        public ResponseEntity<Void> get() {
            return ResponseEntity.ok().build();
        }
    }
}
