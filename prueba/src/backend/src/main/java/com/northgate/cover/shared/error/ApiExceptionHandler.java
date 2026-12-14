package com.northgate.cover.shared.error;

import java.time.LocalDate;
import java.time.temporal.Temporal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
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
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.northgate.cover.shared.Labeled;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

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

	@ExceptionHandler(FieldValidationException.class)
	ResponseEntity<Object> handleFieldValidation(FieldValidationException ex, WebRequest request) {
		return validationProblem(ex, new HttpHeaders(), HttpStatus.BAD_REQUEST, request, ex.errors());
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

	/**
	 * A value of the wrong type (a date that is not a date, a business type that does not exist) is an
	 * input error under its field, not a malformed request; a body that is not JSON stays MALFORMED_REQUEST.
	 */
	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		MismatchedInputException mismatch = mismatchedInput(ex);
		if (mismatch != null) {
			String field = fieldName(mismatch);
			if (field != null) {
				return validationProblem(ex, headers, status, request,
						List.of(new FieldError(field, wrongTypeMessage(field, mismatch.getTargetType()))));
			}
		}
		return super.handleHttpMessageNotReadable(ex, headers, status, request);
	}

	/** A query or path parameter of the wrong type ("?page=abc") is a field error under that parameter. */
	@Override
	protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
			HttpStatusCode status, WebRequest request) {
		String field = ex.getPropertyName();
		if (field == null) {
			return super.handleTypeMismatch(ex, headers, status, request);
		}
		return validationProblem(ex, headers, status, request,
				List.of(new FieldError(field, wrongTypeMessage(field, ex.getRequiredType()))));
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

	/** Jackson's error carries the field path; its own cause (e.g. a date parse error) does not. */
	private static @Nullable MismatchedInputException mismatchedInput(Throwable ex) {
		for (Throwable cause = ex; cause != null; cause = cause.getCause()) {
			if (cause instanceof MismatchedInputException mismatch) {
				return mismatch;
			}
		}
		return null;
	}

	private static @Nullable String fieldName(JacksonException ex) {
		return ex.getPath()
			.stream()
			.map(JacksonException.Reference::getPropertyName)
			.filter(name -> name != null)
			.reduce((first, second) -> first + "." + second)
			.orElse(null);
	}

	private static String wrongTypeMessage(String field, @Nullable Class<?> type) {
		String label = label(field);
		if (type != null && type.isEnum()) {
			String values = Arrays.stream(type.getEnumConstants())
				.map(value -> value instanceof Labeled labeled ? labeled.label() : String.valueOf(value))
				.collect(Collectors.joining(", "));
			return label + " must be one of: " + values + ".";
		}
		if (type != null && (LocalDate.class.equals(type) || Temporal.class.isAssignableFrom(type))) {
			return label + " must be a valid date.";
		}
		if (type != null && (Number.class.isAssignableFrom(type) || type.isPrimitive())) {
			return label + " must be a number.";
		}
		return label + " has a value that is not valid.";
	}

	/** "insuredValue" → "Insured value" (field names follow the form controls, see the API contract). */
	static String label(String field) {
		String last = field.substring(field.lastIndexOf('.') + 1);
		String words = last.replaceAll("([a-z0-9])([A-Z])", "$1 $2").toLowerCase();
		return Character.toUpperCase(words.charAt(0)) + words.substring(1);
	}

	private static String message(MessageSourceResolvable error) {
		return error.getDefaultMessage() != null ? error.getDefaultMessage() : "Invalid value";
	}

}
