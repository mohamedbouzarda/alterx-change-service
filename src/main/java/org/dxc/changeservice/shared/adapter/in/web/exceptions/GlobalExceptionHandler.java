package org.dxc.changeservice.shared.adapter.in.web.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.dxc.changeservice.shared.adapter.in.web.filters.MdcCorrelationIdFilter;
import org.dxc.changeservice.shared.application.exceptions.AbstractApplicationException;
import org.dxc.changeservice.shared.domain.exceptions.AbstractDomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.UnsatisfiedServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.stream.Collectors;
/**
 * Application handler for the global exception use case.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // ── Domain exceptions (business violations) ──────────────────────── 4xx
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(AbstractDomainException.class)
    public ResponseEntity<ErrorResponse> handle(AbstractDomainException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getHttpStatus());
        log.warn("Domain violation [{}] path={}: {}",
                ex.getClass().getSimpleName(), request.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(status)
                .body(error(status, "DOMAIN_RULE_VIOLATION", ex.getMessage(), request));
    }

    // ── Application exceptions (resource not found, duplicates, forbidden) ─ 4xx
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(AbstractApplicationException.class)
    public ResponseEntity<ErrorResponse> handle(AbstractApplicationException ex, HttpServletRequest request) {
        HttpStatus status = HttpStatus.valueOf(ex.getHttpStatus());
        log.warn("Application exception [{}] path={}: {}",
                ex.getClass().getSimpleName(), request.getRequestURI(), ex.getMessage());
        String code = ex.getErrorCode() == null ? applicationCode(status) : ex.getErrorCode();
        return ResponseEntity.status(status)
                .body(error(status, code, ex.getMessage(), request));
    }

    // ── @Valid failures on @RequestBody ──────────────────────────────── 400
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handle(MethodArgumentNotValidException ex,
                                                HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.joining(", "));

        List<ErrorResponse.FieldViolation> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErrorResponse.FieldViolation(
                        fe.getField(),
                        fe.getDefaultMessage(),
                        null))
                .toList();

        log.warn("Request body validation failed path={}: {}", request.getRequestURI(), message);
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "REQUEST_VALIDATION_FAILED",
                        "One or more request fields are invalid.",
                        request.getRequestURI(),
                        correlationId(request),
                        errors));
    }

    // ── @Valid failures on @RequestParam / @PathVariable ─────────────── 400
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ErrorResponse> handle(ConstraintViolationException ex,
                                                HttpServletRequest request) {
        String message = ex.getConstraintViolations().stream()
                .map(cv -> {
                    String path = cv.getPropertyPath().toString();
                    String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                    return field + ": " + cv.getMessage();
                })
                .collect(Collectors.joining(", "));

        List<ErrorResponse.FieldViolation> errors = ex.getConstraintViolations().stream()
                .map(cv -> {
                    String path = cv.getPropertyPath().toString();
                    String field = path.contains(".") ? path.substring(path.lastIndexOf('.') + 1) : path;
                    return new ErrorResponse.FieldViolation(field, cv.getMessage(), null);
                })
                .toList();

        log.warn("Constraint violation path={}: {}", request.getRequestURI(), message);
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "REQUEST_VALIDATION_FAILED",
                        "One or more request parameters are invalid.",
                        request.getRequestURI(),
                        correlationId(request),
                        errors));
    }

    // ── Enum / type mismatch in URL parameters ────────────────────────── 400
    // Example: ?status=INVALID_STATUS → valueOf() throws IllegalArgumentException
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handle(MethodArgumentTypeMismatchException ex,
                                                HttpServletRequest request) {
        Class<?> requiredType = ex.getRequiredType();
        String message = String.format(
                "Invalid value for parameter '%s'. Expected type: %s.",
                ex.getName(),
                requiredType != null ? requiredType.getSimpleName() : "unknown");
        log.warn("Type mismatch path={}: {}", request.getRequestURI(), message);
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "REQUEST_PARAMETER_TYPE_MISMATCH",
                        message,
                        request.getRequestURI(),
                        correlationId(request),
                        List.of(new ErrorResponse.FieldViolation(ex.getName(), message, null))));
    }

    // ── Missing query parameters ─────────────────────────────────────── 400
    /**
     * Handles missing required request parameters.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handle(
            MissingServletRequestParameterException ex,
            HttpServletRequest request) {
        String message = String.format("Required request parameter '%s' of type %s is missing.",
                ex.getParameterName(), ex.getParameterType());
        log.warn("Missing request parameter path={}: {}", request.getRequestURI(), message);
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "REQUEST_MISSING_PARAMETER",
                        message,
                        request.getRequestURI(),
                        correlationId(request),
                        List.of(new ErrorResponse.FieldViolation(ex.getParameterName(), message, null))));
    }

    // ── Unsatisfied request parameters ───────────────────────────────── 400
    /**
     * Handles unsatisfied request parameter combinations.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(UnsatisfiedServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handle(
            UnsatisfiedServletRequestParameterException ex,
            HttpServletRequest request) {
        log.warn("Unsatisfied request parameter conditions path={}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest()
                .body(ErrorResponse.of(
                        HttpStatus.BAD_REQUEST,
                        "REQUEST_PARAMETER_CONDITIONS_NOT_MET",
                        "Request parameters do not satisfy endpoint requirements.",
                        request.getRequestURI(),
                        correlationId(request)));
    }

    // ── Enum parsing in filter controllers ───────────────────────────── 400
    // Example: ChangeStatus.valueOf("INVALID") in FilterChangesController
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handle(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Invalid argument path={}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST, "REQUEST_INVALID_ARGUMENT", ex.getMessage(), request));
    }

    // ── Malformed JSON body ───────────────────────────────────────────── 400
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handle(HttpMessageNotReadableException ex,
                                                HttpServletRequest request) {
        log.warn("Malformed JSON request path={}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.badRequest()
                .body(error(HttpStatus.BAD_REQUEST,
                        "REQUEST_MALFORMED_JSON",
                        "Malformed JSON payload. Please check your request body syntax.",
                        request));
    }

    // ── DB unique constraint violation ────────────────────────────────── 409
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handle(DataIntegrityViolationException ex,
                                                HttpServletRequest request) {
        log.warn("Database constraint violation path={}: {}",
                request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(error(HttpStatus.CONFLICT,
                        "DATA_CONFLICT",
                        "A conflict occurred. The data may already exist or violates a uniqueness constraint.",
                        request));
    }

    // ── Spring Security: role-based access denial ─────────────────────── 403
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ErrorResponse> handle(AuthorizationDeniedException ex, HttpServletRequest request) {
        log.warn("Access denied path={}: {}", request.getRequestURI(), ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(error(HttpStatus.FORBIDDEN,
                        "AUTH_ACCESS_DENIED",
                        "You do not have the required permissions to perform this action.",
                        request));
    }

    // ── Unhandled exceptions (bugs) ───────────────────────────────────── 500
    // Stack trace is intentional here — these are unexpected and need investigation.
    /**
     * Executes the application request.
     *
     * @param ex the caught exception
     * @param request the current web request payload
     * @return handler result
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handle(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception path={} [{}]: {}",
                request.getRequestURI(), ex.getClass().getSimpleName(), ex.getMessage(), ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(error(HttpStatus.INTERNAL_SERVER_ERROR,
                        "INTERNAL_ERROR",
                        "An unexpected internal error occurred. Please contact support.",
                        request));
    }

    private ErrorResponse error(HttpStatus status, String code, String detail, HttpServletRequest request) {
        return ErrorResponse.of(status, code, detail, request.getRequestURI(), correlationId(request));
    }

    private String correlationId(HttpServletRequest request) {
        return request.getHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER);
    }

    private String applicationCode(HttpStatus status) {
        return switch (status) {
            case NOT_FOUND -> "RESOURCE_NOT_FOUND";
            case CONFLICT -> "DATA_CONFLICT";
            case FORBIDDEN -> "AUTH_ACCESS_DENIED";
            default -> "APPLICATION_ERROR";
        };
    }
}
