package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * Problem-detail response returned by the HTTP API when a request cannot be completed.
 *
 * <p>The stable {@code code} supports client-side handling, while {@code correlationId} connects
 * a response to the corresponding server-side log entries.</p>
 *
 * @param type stable URI identifying the problem category
 * @param title HTTP status reason phrase
 * @param status HTTP status code
 * @param code stable application-specific error code
 * @param detail human-readable description of the failure
 * @param instance request path where the failure occurred
 * @param timestamp time at which the response was created
 * @param correlationId request correlation identifier, when available
 * @param errors field-level validation violations
 */
public record ErrorResponse(
        String type,
        String title,
        int status,
        String code,
        String detail,
        String instance,
        Instant timestamp,
        @Nullable String correlationId,
        List<FieldViolation> errors
) {

    private static final String TYPE_BASE = "https://errors.change-service.local/";

    /**
     * Creates an error response without field-level validation violations.
     *
     * @param status HTTP status
     * @param code stable application-specific error code
     * @param detail human-readable failure description
     * @param instance request path where the failure occurred
     * @param correlationId request correlation identifier, when available
     * @return error response
     */
    public static ErrorResponse of(
            HttpStatus status,
            String code,
            String detail,
            String instance,
            @Nullable String correlationId
    ) {
        return of(status, code, detail, instance, correlationId, List.of());
    }
    /**
     * Creates an error response with field-level validation violations.
     *
     * @param status HTTP status
     * @param code stable application-specific error code
     * @param detail human-readable failure description
     * @param instance request path where the failure occurred
     * @param correlationId request correlation identifier, when available
     * @param errors field-level validation violations
     * @return error response
     */
    public static ErrorResponse of(
            HttpStatus status,
            String code,
            String detail,
            String instance,
            @Nullable String correlationId,
            List<FieldViolation> errors
    ) {
        return new ErrorResponse(
                TYPE_BASE + code.toLowerCase().replace('_', '-'),
                status.getReasonPhrase(),
                status.value(),
                code,
                detail,
                instance,
                Instant.now(),
                correlationId,
                List.copyOf(errors)
        );
    }

    /**
     * Describes one field rejected during request validation.
     *
     * @param field rejected request field
     * @param message validation message
     * @param rejectedValue rejected value, when safe to return
     */
    public record FieldViolation(
            String field,
            String message,
            @Nullable Object rejectedValue
    ) {
    }
}
