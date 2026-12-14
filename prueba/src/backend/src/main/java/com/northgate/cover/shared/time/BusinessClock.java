package com.northgate.cover.shared.time;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Component;

/**
 * The single source of "today" for every agent and rule (OS6, A8), in the configured time zone.
 * Never call LocalDate.now() elsewhere.
 * <p>
 * For demos (D29) the date can be moved forward by whole days; time keeps running from there. The
 * offset is held in memory: restarting the backend returns to the real date (api-contract.html §4, T1).
 */
@Component
public class BusinessClock {

	private final Clock clock;

	private final AtomicLong demoDays = new AtomicLong();

	public BusinessClock(Clock clock) {
		this.clock = clock;
	}

	/** Today's business date (T). */
	public LocalDate today() {
		return LocalDate.now(clock).plusDays(demoDays.get());
	}

	/** The time an action is recorded, at the database's precision. */
	public Instant now() {
		return clock.instant().plus(Duration.ofDays(demoDays.get())).truncatedTo(ChronoUnit.MICROS);
	}

	/**
	 * Moves today forward to {@code date}. Only forward, so dates already recorded never lie in the
	 * future; returns false, changing nothing, when {@code date} is not after today.
	 */
	public synchronized boolean moveForwardTo(LocalDate date) {
		LocalDate today = today();
		if (!date.isAfter(today)) {
			return false;
		}
		demoDays.addAndGet(ChronoUnit.DAYS.between(today, date));
		return true;
	}

	/** Back to the real date, as after a restart. For tests that move the date. */
	public void clearDemoDate() {
		demoDays.set(0);
	}

}
