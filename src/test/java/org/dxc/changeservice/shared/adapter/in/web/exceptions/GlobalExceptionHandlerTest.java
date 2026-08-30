package org.dxc.changeservice.shared.adapter.in.web.exceptions;

import org.dxc.changeservice.shared.adapter.in.web.filters.MdcCorrelationIdFilter;
import org.dxc.changeservice.shared.application.exceptions.AbstractApplicationException;
import org.dxc.changeservice.shared.application.exceptions.DependencyUnavailableException;
import org.dxc.changeservice.shared.application.exceptions.DuplicateResourceException;
import org.dxc.changeservice.shared.application.exceptions.ResourceNotFoundException;
import org.dxc.changeservice.shared.domain.exceptions.InvalidValueObjectException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.reflect.Method;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GlobalExceptionHandler web adapter")
class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void given_domain_exception_when_handled_then_unprocessable_entity_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new InvalidValueObjectException("Invalid title"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().code()).isEqualTo("DOMAIN_RULE_VIOLATION");
        assertThat(response.getBody().detail()).isEqualTo("Invalid title");
    }

    @Test
    void given_not_found_application_exception_when_handled_then_not_found_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new ResourceNotFoundException("Change", "change-1"),
                request("/changes/change-1")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().code()).isEqualTo("RESOURCE_NOT_FOUND");
    }

    @Test
    void given_duplicate_application_exception_when_handled_then_conflict_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new DuplicateResourceException("Change", "CHG-1"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().code()).isEqualTo("DATA_CONFLICT");
    }

    @Test
    void given_dependency_unavailable_when_handled_then_service_unavailable_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new DependencyUnavailableException("Org Service"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody().code()).isEqualTo("DEPENDENCY_UNAVAILABLE");
    }

    @Test
    void given_custom_application_exception_when_handled_then_explicit_status_and_code_are_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new TestCustomApplicationException("Business condition violated"),
                request("/resources/1")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(response.getBody().code()).isEqualTo("CUSTOM_BUSINESS_ERROR");
        assertThat(response.getBody().detail()).isEqualTo("Business condition violated");
    }

    private static final class TestCustomApplicationException extends AbstractApplicationException {
        TestCustomApplicationException(String message) {
            super(message);
        }

        @Override
        public int getHttpStatus() {
            return HttpStatus.UNPROCESSABLE_ENTITY.value();
        }

        @Override
        public String getErrorCode() {
            return "CUSTOM_BUSINESS_ERROR";
        }
    }

    @Test
    void given_type_mismatch_when_handled_then_bad_request_response_contains_field_violation() throws Exception {
        Method method = SampleController.class.getMethod("sample", Integer.class);
        MethodArgumentTypeMismatchException exception =
                new MethodArgumentTypeMismatchException("abc", Integer.class, "page", null, new IllegalArgumentException());

        ResponseEntity<ErrorResponse> response = handler.handle(exception, request("/changes"));

        assertThat(method).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().code()).isEqualTo("REQUEST_PARAMETER_TYPE_MISMATCH");
        assertThat(response.getBody().errors()).singleElement()
                .extracting(ErrorResponse.FieldViolation::field)
                .isEqualTo("page");
    }

    @Test
    void given_invalid_argument_when_handled_then_bad_request_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new IllegalArgumentException("Invalid status"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody().code()).isEqualTo("REQUEST_INVALID_ARGUMENT");
    }

    @Test
    void given_database_constraint_violation_when_handled_then_conflict_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new DataIntegrityViolationException("duplicate key"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody().code()).isEqualTo("DATA_CONFLICT");
    }

    @Test
    void given_authorization_denied_when_handled_then_forbidden_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new AuthorizationDeniedException("denied"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().code()).isEqualTo("AUTH_ACCESS_DENIED");
    }

    @Test
    void given_unhandled_exception_when_handled_then_internal_error_response_is_returned() {
        ResponseEntity<ErrorResponse> response = handler.handle(
                new RuntimeException("boom"),
                request("/changes")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody().code()).isEqualTo("INTERNAL_ERROR");
    }

    private static MockHttpServletRequest request(String path) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.addHeader(MdcCorrelationIdFilter.CORRELATION_ID_HEADER, "corr-1");
        return request;
    }

    private static final class SampleController {
        public void sample(Integer page) {
        }
    }
}
