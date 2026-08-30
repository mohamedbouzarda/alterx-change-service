package org.dxc.changeservice.platform.config;

import io.swagger.v3.oas.models.OpenAPI;
import org.dxc.changeservice.platform.config.OpenApiConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("OpenApiConfig")
class OpenApiConfigTest {

    @Test
    void given_open_api_config_when_open_api_is_created_then_bearer_jwt_security_scheme_is_registered() {
        OpenAPI openAPI = new OpenApiConfig().openAPI();

        assertThat(openAPI.getInfo().getTitle()).isEqualTo("Change Service API");
        assertThat(openAPI.getComponents().getSecuritySchemes()).containsKey("BearerJWT");
        assertThat(openAPI.getSecurity()).hasSize(1);
        assertThat(openAPI.getServers()).isNullOrEmpty();
    }
}
