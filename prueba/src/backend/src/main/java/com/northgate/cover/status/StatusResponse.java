package com.northgate.cover.status;

/**
 * Answer to "is it running?". {@code status} is UP only when every part is up,
 * so the UI shows "connected" from that one field.
 */
public record StatusResponse(ComponentStatus status, ComponentStatus database) {

	static StatusResponse of(ComponentStatus database) {
		return new StatusResponse(database, database);
	}

}
