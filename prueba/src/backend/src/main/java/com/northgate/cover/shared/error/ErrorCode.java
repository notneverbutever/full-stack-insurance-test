package com.northgate.cover.shared.error;

import org.springframework.http.HttpStatusCode;

/** Stable, machine-readable codes in the {@code code} field of every Problem Details response. */
public final class ErrorCode {

	public static final String VALIDATION_FAILED = "VALIDATION_FAILED";
	public static final String MALFORMED_REQUEST = "MALFORMED_REQUEST";
	public static final String NOT_FOUND = "NOT_FOUND";
	public static final String METHOD_NOT_ALLOWED = "METHOD_NOT_ALLOWED";
	public static final String UNSUPPORTED_MEDIA_TYPE = "UNSUPPORTED_MEDIA_TYPE";
	public static final String NOT_ACCEPTABLE = "NOT_ACCEPTABLE";
	public static final String CONFLICT = "CONFLICT";
	public static final String INTERNAL_ERROR = "INTERNAL_ERROR";
	public static final String DEMO_CLOCK_DISABLED = "DEMO_CLOCK_DISABLED";

	private ErrorCode() {
	}

	/** Default code for framework errors that have no more specific one. */
	static String forStatus(HttpStatusCode status) {
		return switch (status.value()) {
			case 400 -> MALFORMED_REQUEST;
			case 404 -> NOT_FOUND;
			case 405 -> METHOD_NOT_ALLOWED;
			case 406 -> NOT_ACCEPTABLE;
			case 409 -> CONFLICT;
			case 415 -> UNSUPPORTED_MEDIA_TYPE;
			default -> status.is5xxServerError() ? INTERNAL_ERROR : "HTTP_" + status.value();
		};
	}

}
