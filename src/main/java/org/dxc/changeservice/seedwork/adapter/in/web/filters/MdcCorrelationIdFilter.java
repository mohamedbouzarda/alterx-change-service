package org.dxc.changeservice.seedwork.adapter.in.web.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
/**
 * Injects a correlation ID into the SLF4J MDC for every HTTP request.
 * <p>
 * If the client sends X-Correlation-ID, that value is used (enables end-to-end
 * tracing across microservices). Otherwise, a new UUID is generated.
 * <p>
 * The correlation ID is echoed back in the response header so the client can
 * associate their request with server-side log entries.
 * <p>
 * Usage in logback.xml: %X{correlationId}
 */

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class MdcCorrelationIdFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(MdcCorrelationIdFilter.class);
    private static final Pattern SAFE_CORRELATION_ID = Pattern.compile("[A-Za-z0-9._:-]{1,128}");
    private static final Pattern SENSITIVE_QUERY_PARAMETER =
            Pattern.compile("(?i)(token|password|secret|key|authorization|credential|jwt|refresh_token|access_token)=");
    /**
     * C o r r e l a t i o n  i d  h e a d e r constant.
     */

    public static final String CORRELATION_ID_HEADER = "X-Correlation-ID";
    /**
     * C o r r e l a t i o n  i d  m d c  k e y constant.
     */
    public static final String CORRELATION_ID_MDC_KEY = "correlationId";
    /**
     * Adds the correlation identifier to the request MDC for downstream logging.
     *
     * @param request request payload
     * @param response HTTP servlet response
     * @param filterChain filter chain value
     */
/**
 * Contract for mdc correlation id filter.
 */

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String correlationId = Optional.ofNullable(request.getHeader(CORRELATION_ID_HEADER))
                .filter(h -> !h.isBlank())
                .filter(h -> SAFE_CORRELATION_ID.matcher(h).matches())
                .orElse(UUID.randomUUID().toString());
        long startedAt = System.nanoTime();

        MDC.put(CORRELATION_ID_MDC_KEY, correlationId);
        response.setHeader(CORRELATION_ID_HEADER, correlationId);

        try {
            filterChain.doFilter(request, response);
        } finally {
            logRequestCompleted(request, response, startedAt);
            // CRITICAL: Always remove MDC keys. Thread pool reuse means a stale
            // correlationId from a previous request would appear in the next one.
            MDC.remove(CORRELATION_ID_MDC_KEY);
        }
    }

    private void logRequestCompleted(HttpServletRequest request,
                                     HttpServletResponse response,
                                     long startedAt) {
        long durationMs = (System.nanoTime() - startedAt) / 1_000_000;
        int status = response.getStatus();
        String method = request.getMethod();
        String path = request.getRequestURI();
        String query = request.getQueryString();
        String pathWithQuery = sanitizedPath(path, query);

        if (isLowValueOperationalEndpoint(path)) {
            log.debug("HTTP {} {} completed status={} durationMs={}",
                    method, pathWithQuery, status, durationMs);
            return;
        }

        if (status >= HttpStatus.INTERNAL_SERVER_ERROR.value()) {
            log.error("HTTP {} {} completed status={} durationMs={}",
                    method, pathWithQuery, status, durationMs);
        } else if (status >= HttpStatus.BAD_REQUEST.value()) {
            log.warn("HTTP {} {} completed status={} durationMs={}",
                    method, pathWithQuery, status, durationMs);
        } else {
            log.info("HTTP {} {} completed status={} durationMs={}",
                    method, pathWithQuery, status, durationMs);
        }
    }

    private boolean isLowValueOperationalEndpoint(String path) {
        return "/actuator/health".equals(path) || "/actuator/prometheus".equals(path);
    }

    private String sanitizedPath(String path, String query) {
        if (query == null || query.isBlank()) {
            return path;
        }
        if (SENSITIVE_QUERY_PARAMETER.matcher(query).find()) {
            return path + "?<redacted>";
        }
        return path + "?" + query;
    }
}
