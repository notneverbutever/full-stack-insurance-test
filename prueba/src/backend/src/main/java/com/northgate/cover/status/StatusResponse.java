package com.northgate.cover.status;

import java.time.LocalDate;

/**
 * Answer to "is it running?". {@code status} is UP only when every part is up, so the UI shows
 * "connected" from that one field. {@code today} is the business date every rule uses (OS6).
 */
public record StatusResponse(ComponentStatus status, ComponentStatus database, LocalDate today) {

	static StatusResponse of(ComponentStatus database, LocalDate today) {
		return new StatusResponse(database, database, today);
	}

}
