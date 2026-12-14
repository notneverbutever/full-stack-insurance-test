package com.northgate.cover.shared.error;

import org.springframework.http.HttpStatus;

/**
 * A business refusal: thrown by services, turned into Problem Details with the given status and code.
 * The message is the {@code detail} shown to the agent, so it must be safe and readable.
 */
public class ApiException extends RuntimeException {

	private final HttpStatus status;

	private final String code;

	public ApiException(HttpStatus status, String code, String detail) {
		super(detail);
		this.status = status;
		this.code = code;
	}

	public HttpStatus status() {
		return status;
	}

	public String code() {
		return code;
	}

}
