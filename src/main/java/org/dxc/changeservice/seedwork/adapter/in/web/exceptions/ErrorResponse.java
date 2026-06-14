package org.dxc.changeservice.seedwork.adapter.in.web.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.lang.Nullable;

import java.time.Instant;
import java.util.List;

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

    public static ErrorResponse of(
            HttpStatus status,
            String code,
            String detail,
            String instance,
            @Nullable String correlationId
    ) {
        return of(status, code, detail, instance, correlationId, List.of());
    }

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

    public record FieldViolation(
            String field,
            String message,
            @Nullable Object rejectedValue
    ) {
    }
}
