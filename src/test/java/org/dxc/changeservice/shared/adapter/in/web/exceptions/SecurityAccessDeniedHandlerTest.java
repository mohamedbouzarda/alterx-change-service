package org.dxc.changeservice.shared.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Security access denied handler")
class SecurityAccessDeniedHandlerTest {

    private final SecurityAccessDeniedHandler handler =
            new SecurityAccessDeniedHandler(new ObjectMapper().registerModule(new JavaTimeModule()));

    @Test
    void given_access_denied_exception_when_handle_then_standardized_403_response_written() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/changes");
        request.addHeader("X-Correlation-Id", "corr-456");
        MockHttpServletResponse response = new MockHttpServletResponse();

        handler.handle(request, response, new AccessDeniedException("Forbidden action"));

        assertThat(response.getStatus()).isEqualTo(403);
        assertThat(response.getContentAsString()).contains("AUTH_ACCESS_DENIED");
        assertThat(response.getContentAsString()).contains("corr-456");
        assertThat(response.getContentAsString()).contains("You are authenticated, but you do not have permission");
    }
}
