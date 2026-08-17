package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.dxc.changeservice.seedwork.adapter.in.web.filters.MdcCorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Converts unauthenticated resource-server requests into the service's standard error response.
 */
@Component
public class SecurityAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuthenticationEntryPoint.class);

    private final ObjectMapper objectMapper;

    public SecurityAuthenticationEntryPoint(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    /**
     * Writes a 401 response that preserves the request correlation identifier.
     *
     * @param request current HTTP request
     * @param response HTTP response to write
     * @param authException authentication failure reported by Spring Security
     * @throws IOException if the response cannot be written
     */
    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        AuthenticationError authenticationError = resolveError(authException);
        String correlationId = request.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER);

        response.setHeader(HttpHeaders.WWW_AUTHENTICATE,
                "Bearer error=\"invalid_token\", error_description=\"" + authenticationError.detail() + "\"");

        log.warn("Authentication failed [{}] path={}: {}",
                authenticationError.code(),
                request.getRequestURI(),
                authException.getMessage());

        ApiErrorWriter.write(response, objectMapper, ErrorResponse.of(
                HttpStatus.UNAUTHORIZED,
                authenticationError.code(),
                authenticationError.detail(),
                request.getRequestURI(),
                correlationId
        ));
    }

    private AuthenticationError resolveError(AuthenticationException exception) {
        String message = exception.getMessage() == null ? "" : exception.getMessage();
        String lowerMessage = message.toLowerCase();

        if (exception instanceof OAuth2AuthenticationException oauth2Exception) {
            String description = oauth2Exception.getError().getDescription();
            if (description != null && !description.isBlank()) {
                lowerMessage = description.toLowerCase();
            }
        }

        if (lowerMessage.contains("expired")) {
            return new AuthenticationError(
                    "AUTH_TOKEN_EXPIRED",
                    "Your access token has expired. Please sign in again and retry the request."
            );
        }

        if (lowerMessage.contains("missing") || lowerMessage.contains("not found")
                || lowerMessage.contains("full authentication")) {
            return new AuthenticationError(
                    "AUTH_TOKEN_MISSING",
                    "This endpoint requires a Bearer access token. Authorize Swagger or send an Authorization header."
            );
        }

        return new AuthenticationError(
                "AUTH_TOKEN_INVALID",
                "The access token is invalid or cannot be verified. Please sign in again and retry the request."
        );
    }

    private record AuthenticationError(String code, String detail) {
    }
}
