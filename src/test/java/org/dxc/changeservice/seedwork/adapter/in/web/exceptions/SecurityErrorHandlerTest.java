package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.dxc.changeservice.seedwork.adapter.in.web.filters.MdcCorrelationIdFilter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Security error handlers")
class SecurityErrorHandlerTest {

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void given_expired_token_when_authentication_entry_point_handles_error_then_clear_unauthorized_response_is_returned() throws Exception {
        SecurityAuthenticationEntryPoint entryPoint = new SecurityAuthenticationEntryPoint(objectMapper);
        MockHttpServletRequest request = request("/api/changes");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new OAuth2AuthenticationException(
                new OAuth2Error("invalid_token", "Jwt expired at 2026-05-21T01:00:00Z", null)
        ));

        ErrorResponse error = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(response.getHeader(HttpHeaders.WWW_AUTHENTICATE)).contains("invalid_token");
        assertThat(error.code()).isEqualTo("AUTH_TOKEN_EXPIRED");
        assertThat(error.detail()).contains("expired");
        assertThat(error.instance()).isEqualTo("/api/changes");
        assertThat(error.correlationId()).isEqualTo("test-correlation-id");
    }

    @Test
    void given_access_denied_when_access_denied_handler_handles_error_then_clear_forbidden_response_is_returned() throws Exception {
        SecurityAccessDeniedHandler handler = new SecurityAccessDeniedHandler(objectMapper);
        MockHttpServletRequest request = request("/api/changes");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("Access denied"));

        ErrorResponse error = objectMapper.readValue(response.getContentAsString(), ErrorResponse.class);

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentType()).startsWith(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        assertThat(error.code()).isEqualTo("AUTH_ACCESS_DENIED");
        assertThat(error.detail()).contains("do not have permission");
        assertThat(error.instance()).isEqualTo("/api/changes");
        assertThat(error.correlationId()).isEqualTo("test-correlation-id");
    }

    private MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "test-correlation-id");
        return request;
    }
}
