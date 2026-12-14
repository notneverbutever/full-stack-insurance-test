package com.northgate.cover.shared.time;

import java.time.LocalDate;
import java.time.Month;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * A policy term: 12 months from the start date to the day before the same calendar date one year later.
 * A start on 29 February has no anniversary next year; it is taken as 1 March, so the term ends on
 * 28 February (D27). Days in term are counted, not assumed (365 or 366, D5).
 */
public record Term(LocalDate start, LocalDate end) {

	public Term {
		Objects.requireNonNull(start, "start");
		Objects.requireNonNull(end, "end");
	}

	public static Term startingOn(LocalDate start) {
		Objects.requireNonNull(start, "start");
		boolean leapDay = start.getMonth() == Month.FEBRUARY && start.getDayOfMonth() == 29;
		// LocalDate.plusYears would move 29 Feb to 28 Feb and end the term a day early
		LocalDate anniversary = leapDay ? LocalDate.of(start.getYear() + 1, Month.MARCH, 1) : start.plusYears(1);
		return new Term(start, anniversary.minusDays(1));
	}

	/** Days from start to end, both included. */
	public long days() {
		return ChronoUnit.DAYS.between(start, end) + 1;
	}

}
