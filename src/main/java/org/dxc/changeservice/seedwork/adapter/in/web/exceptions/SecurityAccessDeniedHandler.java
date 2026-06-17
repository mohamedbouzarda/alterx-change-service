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
 * Application handler for the security access denied use case.
 */

@Component
public class SecurityAccessDeniedHandler implements AccessDeniedHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityAccessDeniedHandler.class);

    private final ObjectMapper objectMapper;
    /**
     * Initializes SecurityAccessDeniedHandler with its required collaborators.
     *
     * @param objectMapper object mapper
     */

    public SecurityAccessDeniedHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }
    /**
     * Executes the application request.
     *
     * @param request request payload
     * @param response HTTP servlet response
     * @param accessDeniedException access denied exception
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
