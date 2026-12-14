package com.northgate.cover.status;

import java.time.LocalDate;

/**
 * Answer to "is it running?". {@code status} is UP only when every part is up, so the UI shows
 * "connected" from that one field. {@code today} is the business date every rule uses (OS6);
 * {@code demoClockEnabled} says whether it can be moved forward (D29); {@code reviewLimit} lets the
 * team check the setting after a change (D4).
 */
public record StatusResponse(ComponentStatus status, ComponentStatus database, LocalDate today,
		boolean demoClockEnabled, String reviewLimit) {

	static StatusResponse of(ComponentStatus database, LocalDate today, boolean demoClockEnabled, String reviewLimit) {
		return new StatusResponse(database, database, today, demoClockEnabled, reviewLimit);
	}

}
