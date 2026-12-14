package com.northgate.cover.quote;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;

/** S1.5 AC1–AC3 with the default limit of 500,000.00 (D2). */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class QuoteReviewIntegrationTests {

	@Autowired
	MockMvc mvc;

	static ResultActions createQuote(MockMvc mvc, String insuredValue) throws Exception {
		return mvc.perform(post("/api/quotes").contentType(MediaType.APPLICATION_JSON).content("""
				{"businessName": "Taller Ruiz", "businessType": "WORKSHOP", "insuredValue": "%s",
				 "startDate": "2027-03-15", "createdBy": "Ana López"}""".formatted(insuredValue)));
	}

	@Test
	void atTheLimitNoReviewIsNeeded() throws Exception {
		createQuote(mvc, "500000.00").andExpect(status().isCreated())
			.andExpect(jsonPath("$.review.status").value("NOT_REQUIRED"))
			.andExpect(jsonPath("$.review.limit").value("500000.00"))
			.andExpect(jsonPath("$.review.reason").isEmpty())
			.andExpect(jsonPath("$.review.decision").isEmpty());
	}

	@Test
	void oneCentAboveTheLimitNeedsReviewAndSaysWhy() throws Exception {
		createQuote(mvc, "500000.01").andExpect(status().isCreated())
			.andExpect(jsonPath("$.review.status").value("NEEDS_REVIEW"))
			.andExpect(jsonPath("$.review.limit").value("500000.00"))
			.andExpect(jsonPath("$.review.reason")
				.value("Insured value above 500,000.00 — must be approved by an agent other than its creator"));
	}

	@Test
	void theDecisionIsSavedAndShownAgainWhenTheQuoteIsOpened() throws Exception {
		String location = createQuote(mvc, "600000.00").andReturn().getResponse().getHeader("Location");
		mvc.perform(get(location))
			.andExpect(jsonPath("$.review.status").value("NEEDS_REVIEW"))
			.andExpect(jsonPath("$.review.limit").value("500000.00"));
	}

	@Test
	void statusReportsTheLimitInForce() throws Exception {
		mvc.perform(get("/api/status")).andExpect(jsonPath("$.reviewLimit").value("500000.00"));
	}

}
