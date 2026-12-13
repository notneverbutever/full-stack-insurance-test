package com.northgate.cover.shared.error;

import java.util.List;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * The single API error format (RFC 9457 Problem Details, NFR2): every error carries
 * {@code status}, {@code title}, {@code detail} and a stable {@code code}; input errors add
 * {@code errors[]} with {@code field} and {@code message}.
 */
@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

	static final String CODE = "code";

	static final String ERRORS = "errors";

	@ExceptionHandler(ApiException.class)
	ProblemDetail handleApiException(ApiException ex) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(ex.status(), ex.getMessage());
		problem.setProperty(CODE, ex.code());
		return problem;
	}

	@ExceptionHandler(Exception.class)
	ProblemDetail handleUnexpected(Exception ex) {
		log.error("Unexpected error", ex);
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
				"Something went wrong on our side. Please try again.");
		problem.setProperty(CODE, ErrorCode.INTERNAL_ERROR);
		return problem;
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		return validationProblem(ex, headers, status, request, fieldErrors(ex.getBindingResult()));
	}

	@Override
	protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		List<FieldError> errors = ex.getParameterValidationResults()
			.stream()
			.flatMap(result -> result.getResolvableErrors()
				.stream()
				.map(error -> new FieldError(result.getMethodParameter().getParameterName(), message(error))))
			.toList();
		return validationProblem(ex, headers, status, request, errors);
	}

	/** Adds the default {@code code} to every framework error that does not have one yet. */
	@Override
	protected ResponseEntity<Object> handleExceptionInternal(Exception ex, @Nullable Object body, HttpHeaders headers,
			HttpStatusCode statusCode, WebRequest request) {
		Object problemBody = (body != null) ? body : createProblemDetail(ex, statusCode, ex.getMessage(), null, null, request);
		if (problemBody instanceof ProblemDetail problem
				&& (problem.getProperties() == null || !problem.getProperties().containsKey(CODE))) {
			problem.setProperty(CODE, ErrorCode.forStatus(statusCode));
		}
		return super.handleExceptionInternal(ex, problemBody, headers, statusCode, request);
	}

	private ResponseEntity<Object> validationProblem(Exception ex, HttpHeaders headers, HttpStatusCode status,
			WebRequest request, List<FieldError> errors) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, "Some details are not valid.");
		problem.setTitle("Invalid request");
		problem.setProperty(CODE, ErrorCode.VALIDATION_FAILED);
		problem.setProperty(ERRORS, errors);
		return handleExceptionInternal(ex, problem, headers, status, request);
	}

	private static List<FieldError> fieldErrors(BindingResult result) {
		return Stream.concat(
				result.getFieldErrors().stream().map(error -> new FieldError(error.getField(), message(error))),
				result.getGlobalErrors().stream().map(error -> new FieldError(null, message(error))))
			.toList();
	}

	private static String message(MessageSourceResolvable error) {
		return error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value";
	}

}
