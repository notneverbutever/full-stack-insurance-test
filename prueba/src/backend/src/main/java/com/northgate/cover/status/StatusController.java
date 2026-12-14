package com.northgate.cover.status;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/status")
class StatusController {

	private final StatusService statusService;

	StatusController(StatusService statusService) {
		this.statusService = statusService;
	}

	/** Always 200 while the backend runs; the body says whether the database is reachable. */
	@GetMapping
	StatusResponse status() {
		return statusService.current();
	}

}
