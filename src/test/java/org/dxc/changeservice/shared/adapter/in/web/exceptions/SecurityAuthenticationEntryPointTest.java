package org.dxc.changeservice.shared.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.InsufficientAuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Security authentication entry point")
class SecurityAuthenticationEntryPointTest {

    private final SecurityAuthenticationEntryPoint entryPoint =
            new SecurityAuthenticationEntryPoint(new ObjectMapper().registerModule(new JavaTimeModule()));

    @Test
    void given_expired_token_when_commence_then_auth_token_expired_response_written() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        request.addHeader("X-Correlation-Id", "corr-123");
        MockHttpServletResponse response = new MockHttpServletResponse();

        OAuth2Error error = new OAuth2Error("invalid_token", "Jwt is expired", null);
        entryPoint.commence(request, response, new OAuth2AuthenticationException(error));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("AUTH_TOKEN_EXPIRED");
        assertThat(response.getContentAsString()).contains("corr-123");
        assertThat(response.getHeader("WWW-Authenticate")).contains("invalid_token");
    }

    @Test
    void given_missing_token_when_commence_then_auth_token_missing_response_written() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException("Full authentication is required"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("AUTH_TOKEN_MISSING");
    }

    @Test
    void given_generic_invalid_token_when_commence_then_auth_token_invalid_response_written() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException("Invalid signature"));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("AUTH_TOKEN_INVALID");
    }

    @Test
    void given_null_message_exception_when_commence_then_auth_token_invalid_response_written() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        MockHttpServletResponse response = new MockHttpServletResponse();

        entryPoint.commence(request, response, new InsufficientAuthenticationException(null));

        assertThat(response.getStatus()).isEqualTo(401);
        assertThat(response.getContentAsString()).contains("AUTH_TOKEN_INVALID");
    }
}
