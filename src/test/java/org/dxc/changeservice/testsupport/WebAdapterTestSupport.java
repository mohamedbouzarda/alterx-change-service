package org.dxc.changeservice.testsupport;

import org.dxc.changeservice.platform.config.SecurityConfig;
import org.dxc.changeservice.platform.config.ApiVersioningConfig;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.GlobalExceptionHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.SecurityAccessDeniedHandler;
import org.dxc.changeservice.shared.adapter.in.web.exceptions.SecurityAuthenticationEntryPoint;
import org.dxc.changeservice.shared.adapter.in.web.utils.KeycloakRoleConverter;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.mapping.JpaMetamodelMappingContext;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("test")
@Import({
        ApiVersioningConfig.class,
        SecurityConfig.class,
        KeycloakRoleConverter.class,
        SecurityAuthenticationEntryPoint.class,
        SecurityAccessDeniedHandler.class,
        GlobalExceptionHandler.class
})
public abstract class WebAdapterTestSupport {

    @MockitoBean
    @SuppressWarnings("unused")
    private JpaMetamodelMappingContext jpaMetamodelMappingContext;

    @MockitoBean(name = "auditorAware")
    @SuppressWarnings("unused")
    private AuditorAware<String> auditorAware;

    @MockitoBean
    @SuppressWarnings("unused")
    private JwtDecoder jwtDecoder;

    protected static JwtRequestPostProcessor jwtWithRole(String subject, String role) {
        return jwt()
                .jwt(jwt -> jwt.subject(subject))
                .authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }
}
