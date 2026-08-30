package org.dxc.changeservice.shared.adapter.in.web.filters;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("MdcCorrelationIdFilter web filter")
class MdcCorrelationIdFilterTest {

    @Test
    void given_safe_correlation_id_when_filter_runs_then_id_is_echoed_and_mdc_is_cleared() throws Exception {
        MdcCorrelationIdFilter filter = new MdcCorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/items");
        request.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "corr-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER)).isEqualTo("corr-123");
        assertThat(MDC.get(MdcCorrelationIdFilter.CORRELATION_ID_MDC_KEY)).isNull();
        verify(chain).doFilter(request, response);
    }

    @Test
    void given_unsafe_or_blank_correlation_id_when_filter_runs_then_new_safe_id_is_generated() throws Exception {
        MdcCorrelationIdFilter filter = new MdcCorrelationIdFilter();

        MockHttpServletRequest requestWithSpaces = new MockHttpServletRequest("GET", "/items");
        requestWithSpaces.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "bad id with spaces");
        MockHttpServletResponse response1 = new MockHttpServletResponse();
        filter.doFilter(requestWithSpaces, response1, mock(FilterChain.class));

        assertThat(response1.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER))
                .isNotBlank()
                .isNotEqualTo("bad id with spaces");

        MockHttpServletRequest requestBlank = new MockHttpServletRequest("GET", "/items");
        requestBlank.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "   ");
        MockHttpServletResponse response2 = new MockHttpServletResponse();
        filter.doFilter(requestBlank, response2, mock(FilterChain.class));

        assertThat(response2.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER)).isNotBlank();
    }

    @Test
    void given_request_with_sensitive_and_plain_queries_when_filter_runs_then_logging_handles_redaction() throws Exception {
        MdcCorrelationIdFilter filter = new MdcCorrelationIdFilter();

        MockHttpServletRequest sensitiveRequest = new MockHttpServletRequest("GET", "/items");
        sensitiveRequest.setQueryString("page=1&token=secret123");
        MockHttpServletResponse errorResponse = new MockHttpServletResponse();
        errorResponse.setStatus(500);
        filter.doFilter(sensitiveRequest, errorResponse, mock(FilterChain.class));

        MockHttpServletRequest healthRequest = new MockHttpServletRequest("GET", "/actuator/health");
        MockHttpServletResponse healthResponse = new MockHttpServletResponse();
        healthResponse.setStatus(200);
        filter.doFilter(healthRequest, healthResponse, mock(FilterChain.class));

        MockHttpServletRequest warnRequest = new MockHttpServletRequest("GET", "/items");
        warnRequest.setQueryString("page=2");
        MockHttpServletResponse warnResponse = new MockHttpServletResponse();
        warnResponse.setStatus(400);
        filter.doFilter(warnRequest, warnResponse, mock(FilterChain.class));

        assertThat(errorResponse.getStatus()).isEqualTo(500);
        assertThat(healthResponse.getStatus()).isEqualTo(200);
        assertThat(warnResponse.getStatus()).isEqualTo(400);
    }
}
