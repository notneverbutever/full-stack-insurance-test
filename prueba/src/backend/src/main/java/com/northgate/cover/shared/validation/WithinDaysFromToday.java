package com.northgate.cover.shared.validation;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.ElementType.RECORD_COMPONENT;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * The date must be between today (T, from the business clock) and T + {@link #maxDays()}, both included.
 * Checked together with the other field rules, so every field error is reported at once (S1.3 AC2).
 * The message names both dates, e.g. "Start date must be between 10 Mar 2027 and 9 May 2027."
 */
@Documented
@Constraint(validatedBy = WithinDaysFromTodayValidator.class)
@Target({ FIELD, PARAMETER, RECORD_COMPONENT })
@Retention(RUNTIME)
public @interface WithinDaysFromToday {

	int maxDays();

	/** Field label at the start of the message, e.g. "Start date". */
	String label();

	String message() default "";

	Class<?>[] groups() default {};

	Class<? extends Payload>[] payload() default {};

}
