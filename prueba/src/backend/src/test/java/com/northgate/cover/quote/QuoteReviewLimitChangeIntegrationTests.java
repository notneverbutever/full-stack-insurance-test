package com.northgate.cover.quote;

import static com.northgate.cover.quote.QuoteReviewIntegrationTests.createQuote;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;
import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.review.ReviewRule;

/**
 * S1.5 AC3 / D21: after the limit is changed to 750,000.00, new quotes use it, and a quote created under
 * the old limit keeps its saved decision and reason.
 */
@SpringBootTest(properties = "northgate.review-limit=750000.00")
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class QuoteReviewLimitChangeIntegrationTests {

	@Autowired
	MockMvc mvc;

	@Autowired
	QuoteRepository quotes;

	@Test
	void newQuotesUseTheNewLimit() throws Exception {
		createQuote(mvc, "600000.00").andExpect(jsonPath("$.review.status").value("NOT_REQUIRED"))
			.andExpect(jsonPath("$.review.limit").value("750000.00"));
		createQuote(mvc, "750000.01").andExpect(jsonPath("$.review.status").value("NEEDS_REVIEW"))
			.andExpect(jsonPath("$.review.reason")
				.value("Insured value above 750,000.00 — must be approved by an agent other than its creator"));
		mvc.perform(get("/api/status")).andExpect(jsonPath("$.reviewLimit").value("750000.00"));
	}

	@Test
	void aQuoteCreatedUnderTheOldLimitKeepsItsDecisionAndReason() throws Exception {
		// Saved as it would have been while the limit was 500,000.00
		Quote earlier = quotes.save(Quote.create("Old Ltd", BusinessType.WORKSHOP, new BigDecimal("600000.00"),
				LocalDate.of(2027, 3, 15), new BigDecimal("2970.00"), new ReviewRule(new BigDecimal("500000.00")),
				"Ana López", FixedClockConfiguration.TODAY, FixedClockConfiguration.NOW));

		mvc.perform(get("/api/quotes/" + earlier.getId()))
			.andExpect(jsonPath("$.review.status").value("NEEDS_REVIEW"))
			.andExpect(jsonPath("$.review.limit").value("500000.00"))
			.andExpect(jsonPath("$.review.reason")
				.value("Insured value above 500,000.00 — must be approved by an agent other than its creator"));
	}

}
