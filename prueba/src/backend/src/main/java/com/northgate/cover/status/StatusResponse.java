package com.northgate.cover.status;

/** Answer to "is it running?". Database state is added in T0.2. */
public record StatusResponse(String status) {

	public static StatusResponse up() {
		return new StatusResponse("UP");
	}

}
