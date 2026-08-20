package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Utility for writing api error output.
 */
public final class ApiErrorWriter {

    private ApiErrorWriter() {
    }

    /**
     * Writes a structured API error response to the HTTP response stream.
     *
     * @param response HTTP servlet response
     * @param objectMapper JSON object mapper
     * @param error structured error payload
     * @throws IOException if writing to the response output stream fails
     */
    public static void write(HttpServletResponse response,
                             ObjectMapper objectMapper,
                             ErrorResponse error) throws IOException {
        response.setStatus(error.status());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), error);
    }
}
