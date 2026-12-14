package com.northgate.cover.status;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;
import com.northgate.cover.shared.time.BusinessClock;

import tools.jackson.databind.json.JsonMapper;

/** D29 on PostgreSQL with NORTHGATE_DEMO_CLOCK=true; real date fixed at 10 Mar 2027. */
@SpringBootTest(properties = "northgate.demo-clock=true")
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class DemoDateIntegrationTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	BusinessClock clock;

	@AfterEach
	void backToTheRealDate() {
		clock.clearDemoDate();
	}

	private org.springframework.test.web.servlet.ResultActions moveTo(String body) throws Exception {
		return mvc.perform(put("/api/demo/today").contentType(MediaType.APPLICATION_JSON).content(body));
	}

	@Test
	void statusSaysTheDemoClockIsOn() throws Exception {
		mvc.perform(get("/api/status"))
			.andExpect(jsonPath("$.today").value("2027-03-10"))
			.andExpect(jsonPath("$.demoClockEnabled").value(true));
	}

	@Test
	void aQuoteShowsAsExpiredOnceTheDateMovesPastItsLastValidDay() throws Exception {
		String created = mvc
			.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
					{"businessName":"Taller Ruiz","businessType":"WORKSHOP","insuredValue":"100000.00",
					 "startDate":"2027-03-15","createdBy":"Ana López"}"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.lastValidDate").value("2027-04-08"))
			.andReturn()
			.getResponse()
			.getContentAsString();
		long id = JsonMapper.builder().build().readTree(created).get("id").asLong();

		moveTo("{\"today\":\"2027-04-08\"}").andExpect(status().isOk()).andExpect(jsonPath("$.today").value("2027-04-08"));
		mvc.perform(get("/api/quotes/" + id)).andExpect(jsonPath("$.state").value("OPEN"));

		moveTo("{\"today\":\"2027-04-09\"}").andExpect(status().isOk());
		mvc.perform(get("/api/quotes/" + id)).andExpect(jsonPath("$.state").value("EXPIRED"));
		mvc.perform(get("/api/quotes")).andExpect(jsonPath("$.items[0].state").value("EXPIRED"));
		mvc.perform(get("/api/status")).andExpect(jsonPath("$.today").value("2027-04-09"));
	}

	@Test
	void newQuotesUseTheMovedDate() throws Exception {
		moveTo("{\"today\":\"2027-04-09\"}").andExpect(status().isOk());

		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName":"Taller Ruiz","businessType":"WORKSHOP","insuredValue":"100000.00",
				 "startDate":"2027-03-15","createdBy":"Ana López"}"""))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].message").value("Start date must be between 9 Apr 2027 and 8 Jun 2027."));
		mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName":"Taller Ruiz","businessType":"WORKSHOP","insuredValue":"100000.00",
				 "startDate":"2027-04-09","createdBy":"Ana López"}"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.createdOn").value("2027-04-09"))
			.andExpect(jsonPath("$.lastValidDate").value("2027-05-08"));
	}

	@Test
	void refusesTodayOrAnEarlierDateUnderTheTodayField() throws Exception {
		moveTo("{\"today\":\"2027-03-10\"}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors[0].field").value("today"))
			.andExpect(jsonPath("$.errors[0].message").value("Demo date must be after 10 Mar 2027."));
		moveTo("{\"today\":\"2027-03-09\"}").andExpect(status().isBadRequest());
		mvc.perform(get("/api/status")).andExpect(jsonPath("$.today").value("2027-03-10"));
	}

	@Test
	void refusesAMissingOrInvalidDate() throws Exception {
		moveTo("{}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("today"))
			.andExpect(jsonPath("$.errors[0].message").value("Demo date is required."));
		moveTo("{\"today\":\"9 Apr\"}").andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("today"))
			.andExpect(jsonPath("$.errors[0].message").value("Today must be a valid date."));
	}

}
