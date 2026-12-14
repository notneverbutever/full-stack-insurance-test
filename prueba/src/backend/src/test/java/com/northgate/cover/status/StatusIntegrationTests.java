package com.northgate.cover.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.northgate.cover.TestcontainersConfiguration;

/** Whole application against a real PostgreSQL. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class StatusIntegrationTests {

	@Autowired
	MockMvc mvc;

	@Test
	void statusReportsBackendAndDatabaseUp() throws Exception {
		mvc.perform(get("/api/status"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.status").value("UP"))
			.andExpect(jsonPath("$.database").value("UP"))
			.andExpect(jsonPath("$.today").isString())
			.andExpect(jsonPath("$.demoClockEnabled").value(false));
	}

	@Test
	void demoDateCannotBeMovedUnlessTheDemoClockIsOn() throws Exception {
		mvc.perform(put("/api/demo/today").contentType(MediaType.APPLICATION_JSON).content("{\"today\":\"2099-01-01\"}"))
			.andExpect(status().isConflict())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.code").value("DEMO_CLOCK_DISABLED"))
			.andExpect(jsonPath("$.detail").value("The demo date can only be changed when NORTHGATE_DEMO_CLOCK is true."));
	}

	@Test
	void actuatorHealthIncludesDatabase() throws Exception {
		mvc.perform(get("/actuator/health"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.status").value("UP"));
	}

}
