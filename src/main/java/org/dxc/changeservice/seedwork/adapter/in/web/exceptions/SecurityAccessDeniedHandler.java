package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dxc.changeservice.seedwork.adapter.in.web.filters.MdcCorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Converts authenticated-but-unauthorized requests into the service's standard 403 error response.
 *
 * <p>The handler preserves the correlation ID supplied by {@link MdcCorrelationIdFilter}, allowing a
 * caller and the service logs to correlate the denied request without disclosing authorization details.</p>
 */
@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityAccessDeniedHandler.class);

    private final ObjectMapper objectMapper;

    public SecurityAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Handles an authorization failure after Spring Security has authenticated the caller.
     *
     * @param request the denied HTTP request
     * @param response the HTTP response to populate
     * @param accessDeniedException the authorization failure raised by Spring Security
     * @throws IOException if the standardized error response cannot be written
     */
    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        String correlationId = request.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER);

        log.warn("Authorization denied path={}: {}",
                request.getRequestURI(), accessDeniedException.getMessage());

        ApiErrorWriter.write(response, objectMapper, ErrorResponse.of(
                HttpStatus.FORBIDDEN,
                "AUTH_ACCESS_DENIED",
                "You are authenticated, but you do not have permission to access this resource.",
                request.getRequestURI(),
                correlationId
        ));
    }
}
