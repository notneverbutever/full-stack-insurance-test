package com.northgate.cover.shared.validation;

import java.time.LocalDate;

import com.northgate.cover.shared.Formats;
import com.northgate.cover.shared.time.BusinessClock;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/** Created by Spring, so it reads "today" from the one business clock (OS6). */
public class WithinDaysFromTodayValidator implements ConstraintValidator<WithinDaysFromToday, LocalDate> {

	private final BusinessClock clock;

	private int maxDays;

	private String label;

	public WithinDaysFromTodayValidator(BusinessClock clock) {
		this.clock = clock;
	}

	@Override
	public void initialize(WithinDaysFromToday annotation) {
		this.maxDays = annotation.maxDays();
		this.label = annotation.label();
	}

	@Override
	public boolean isValid(LocalDate value, ConstraintValidatorContext context) {
		if (value == null) {
			return true; // "required" is a separate rule (@NotNull)
		}
		LocalDate from = clock.today();
		LocalDate to = from.plusDays(maxDays);
		if (!value.isBefore(from) && !value.isAfter(to)) {
			return true;
		}
		context.disableDefaultConstraintViolation();
		// Message has no { } or $ characters, so it is used as is, not interpolated
		context.buildConstraintViolationWithTemplate(
				label + " must be between " + Formats.date(from) + " and " + Formats.date(to) + ".")
			.addConstraintViolation();
		return false;
	}

}
