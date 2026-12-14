package com.northgate.cover.status;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(StatusController.class)
class StatusControllerTests {

	@Autowired
	MockMvc mvc;

	@MockitoBean
	StatusService statusService;

	@Test
	void reportsDatabaseDownWithSuccessResponse() throws Exception {
		given(statusService.current()).willReturn(StatusResponse.of(ComponentStatus.DOWN, java.time.LocalDate.of(2027, 3, 10), false, "500000.00"));

		mvc.perform(get("/api/status"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("DOWN"))
			.andExpect(jsonPath("$.database").value("DOWN"))
			.andExpect(jsonPath("$.today").value("2027-03-10"))
			.andExpect(jsonPath("$.reviewLimit").value("500000.00"));
	}

}
