package org.dxc.changeservice.seedwork.adapter.in.web.filters;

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
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        request.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "corr-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertThat(response.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER)).isEqualTo("corr-123");
        assertThat(MDC.get(MdcCorrelationIdFilter.CORRELATION_ID_MDC_KEY)).isNull();
        verify(chain).doFilter(request, response);
    }

    @Test
    void given_unsafe_correlation_id_when_filter_runs_then_new_safe_id_is_generated() throws Exception {
        MdcCorrelationIdFilter filter = new MdcCorrelationIdFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/changes");
        request.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "bad id with spaces");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, mock(FilterChain.class));

        assertThat(response.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER))
                .isNotBlank()
                .isNotEqualTo("bad id with spaces");
    }
}
