package com.northgate.cover.shared.error;

import java.util.List;

/** An input error found by a service rather than by Bean Validation; same 400 VALIDATION_FAILED shape. */
public class FieldValidationException extends RuntimeException {

	private final List<FieldError> errors;

	public FieldValidationException(FieldError... errors) {
		super(errors.length > 0 ? errors[0].message() : "Some details are not valid.");
		this.errors = List.of(errors);
	}

	public List<FieldError> errors() {
		return errors;
	}

}
