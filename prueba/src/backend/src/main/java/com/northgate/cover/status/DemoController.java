package com.northgate.cover.status;

import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Demo date (D29): moves the business date forward so expiry can be shown in the browser. */
@RestController
@RequestMapping("/api/demo")
class DemoController {

	private final StatusService statusService;

	DemoController(StatusService statusService) {
		this.statusService = statusService;
	}

	@PutMapping("/today")
	StatusResponse moveToday(@RequestBody DemoDateRequest request) {
		return statusService.moveToday(request.today());
	}

}
