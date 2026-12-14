package com.northgate.cover.status;

import java.time.LocalDate;

/** Body of PUT /api/demo/today. Checked in the service, after the demo clock is known to be on (409 before 400). */
record DemoDateRequest(LocalDate today) {
}
