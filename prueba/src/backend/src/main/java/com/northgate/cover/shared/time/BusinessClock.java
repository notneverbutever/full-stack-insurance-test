package com.northgate.cover.shared.time;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Component;

/**
 * The single source of "today" for every agent and rule (OS6, A8), in the configured time zone.
 * Never call LocalDate.now() elsewhere.
 */
@Component
public class BusinessClock {

	private final Clock clock;

	public BusinessClock(Clock clock) {
		this.clock = clock;
	}

	/** Today's business date (T). */
	public LocalDate today() {
		return LocalDate.now(clock);
	}

	/** The time an action is recorded, at the database's precision. */
	public Instant now() {
		return clock.instant().truncatedTo(ChronoUnit.MICROS);
	}

}
