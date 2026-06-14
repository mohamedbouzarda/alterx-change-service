package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.util.List;

/**
 * HTTP response payload for error.
 *
 * @param type problem type URI
 * @param title title text
 * @param status lifecycle status
 * @param code stable application error code
 * @param detail human-readable problem detail
 * @param instance request path where the problem occurred
 * @param timestamp error response timestamp
 * @param correlationId correlation identifier for tracing the request
 * @param errors field-level validation errors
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
     * Creates a value object from the supplied input.
     *
     * @param status HTTP status
     * @param code code value
     * @param detail detail value
     * @param instance instance value
     * @param correlationId correlation id value
     * @return result
     */
    public static ErrorResponse of(
            HttpStatus status,
            String code,
            String detail,
            String instance,
    /**
     * Creates a value object from the supplied input.
     *
     * @param status HTTP status
     * @param code code value
     * @param detail detail value
     * @param instance instance value
     * @param correlationId correlation id value
     * @param errors errors value
     * @return result
     */
            @Nullable String correlationId
    ) {
        return of(status, code, detail, instance, correlationId, List.of());
    }
    /**
     * Returns the of operation.
     *
     * @param status status value
     * @param code code value
     * @param detail detail value
     * @param instance instance value
     * @param correlationId correlation id value
     * @param errors errors value
     *
     * @return result of the operation
     */

    public static ErrorResponse of(
            HttpStatus status,
            String code,
            String detail,
            String instance,
    /**
 * Data carrier for field violation.
 *
 * @param field field name
 * @param message validation message
 * @param rejectedValue rejected field value
 */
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
 * Returns the field violation operation.
 *
 * @param field field value
 * @param message message value
 * @param rejectedValue rejected value
 *
 */

public record FieldViolation(
            String field,
            String message,
            @Nullable Object rejectedValue
    ) {
    }
}
