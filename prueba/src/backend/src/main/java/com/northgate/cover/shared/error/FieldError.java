package com.northgate.cover.shared.error;

/**
 * One input error. {@code field} matches the request property (and the form control);
 * it is null for an error about the request as a whole, shown at the top of the form.
 */
public record FieldError(String field, String message) {
}
