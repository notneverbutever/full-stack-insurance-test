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
		given(statusService.current()).willReturn(StatusResponse.of(ComponentStatus.DOWN));

		mvc.perform(get("/api/status"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("DOWN"))
			.andExpect(jsonPath("$.database").value("DOWN"));
	}

}
