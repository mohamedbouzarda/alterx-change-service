package org.dxc.changeservice.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
/**
 * Configuration for open api.
 */
@Configuration
public class OpenApiConfig {
    /**
     * Builds the OpenAPI metadata for the service.
     *
     * @return result
     */
    @Bean
    public OpenAPI openAPI() {
        final String securitySchemeName = "BearerJWT";
        return new OpenAPI()
                .info(new Info()
                        .title("Change Service API")
                        .version("1.0.0")
                        .description("Change Management bounded context"))
                .addServersItem(new Server().url("/api/v1").description("Version 1"))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }
}
