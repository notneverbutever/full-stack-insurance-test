package com.northgate.cover.quote;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import com.northgate.cover.FixedClockConfiguration;
import com.northgate.cover.TestcontainersConfiguration;
import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.review.ReviewRule;

/** S1.4 AC1, AC3, AC4 on PostgreSQL; today is fixed at 10 Mar 2027. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({ TestcontainersConfiguration.class, FixedClockConfiguration.class })
class QuoteListIntegrationTests {

	private static final ReviewRule LIMIT_500K = new ReviewRule(new BigDecimal("500000.00"));

	@Autowired
	MockMvc mvc;

	@Autowired
	QuoteRepository quotes;

	@Autowired
	JdbcTemplate jdbc;

	@BeforeEach
	void startEmpty() {
		jdbc.execute("truncate table quote restart identity cascade");
	}

	/** Quote n created n minutes after 08:00 on {@code createdOn}, starting 5 days later. */
	private Quote save(int n, String insuredValue, LocalDate createdOn) {
		return save(n, insuredValue, createdOn, createdOn.plusDays(5));
	}

	private Quote save(int n, String insuredValue, LocalDate createdOn, LocalDate startDate) {
		Instant createdAt = createdOn.atTime(8, 0).toInstant(java.time.ZoneOffset.UTC).plus(n, ChronoUnit.MINUTES);
		return quotes.save(Quote.create("Business " + n, BusinessType.OFFICE, new BigDecimal(insuredValue),
				startDate, new BigDecimal("150.00"), LIMIT_500K, "Ana López", createdOn, createdAt));
	}

	@Test
	void listsTenPerPageNewestCreatedFirst() throws Exception {
		for (int n = 1; n <= 23; n++) {
			save(n, "100000.00", FixedClockConfiguration.TODAY);
		}

		mvc.perform(get("/api/quotes"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.page").value(0))
			.andExpect(jsonPath("$.size").value(10))
			.andExpect(jsonPath("$.totalItems").value(23))
			.andExpect(jsonPath("$.totalPages").value(3))
			.andExpect(jsonPath("$.items.length()").value(10))
			.andExpect(jsonPath("$.items[0].businessName").value("Business 23"))
			.andExpect(jsonPath("$.items[9].businessName").value("Business 14"));

		mvc.perform(get("/api/quotes").param("page", "2"))
			.andExpect(jsonPath("$.page").value(2))
			.andExpect(jsonPath("$.items[*].businessName").value(contains("Business 3", "Business 2", "Business 1")));

		mvc.perform(get("/api/quotes").param("page", "3"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items.length()").value(0))
			.andExpect(jsonPath("$.totalItems").value(23));
	}

	@Test
	void newestFirstFollowsCreationTimeNotInsertionOrder() throws Exception {
		Quote older = save(1, "100000.00", FixedClockConfiguration.TODAY.minusDays(2));
		Quote newer = save(2, "100000.00", FixedClockConfiguration.TODAY);
		Quote middle = save(3, "100000.00", FixedClockConfiguration.TODAY.minusDays(1));

		mvc.perform(get("/api/quotes"))
			.andExpect(jsonPath("$.items[*].id").value(contains(newer.getId().intValue(),
					middle.getId().intValue(), older.getId().intValue())));
	}

	@Test
	void eachRowShowsItsKeyDetailsStateAndReviewStatus() throws Exception {
		save(1, "600000.00", FixedClockConfiguration.TODAY);
		save(2, "100000.00", FixedClockConfiguration.TODAY.minusDays(30)); // C+30 = today → Expired (D9)
		save(3, "100000.00", FixedClockConfiguration.TODAY.minusDays(29)); // C+29 = today → still Open

		mvc.perform(get("/api/quotes"))
			.andExpect(jsonPath("$.items[0].businessName").value("Business 1"))
			.andExpect(jsonPath("$.items[0].businessType").value("OFFICE"))
			.andExpect(jsonPath("$.items[0].createdOn").value("2027-03-10"))
			.andExpect(jsonPath("$.items[0].lastValidDate").value("2027-04-08"))
			.andExpect(jsonPath("$.items[0].annualPremium").value("150.00"))
			.andExpect(jsonPath("$.items[0].reviewStatus").value("NEEDS_REVIEW"))
			.andExpect(jsonPath("$.items[0].state").value("OPEN"))
			.andExpect(jsonPath("$.items[1].businessName").value("Business 3"))
			.andExpect(jsonPath("$.items[1].reviewStatus").value("NOT_REQUIRED"))
			.andExpect(jsonPath("$.items[1].state").value("OPEN"))
			.andExpect(jsonPath("$.items[2].businessName").value("Business 2"))
			.andExpect(jsonPath("$.items[2].state").value("EXPIRED"));
	}

	@Test
	void anEmptyListIsNotAnError() throws Exception {
		mvc.perform(get("/api/quotes"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items.length()").value(0))
			.andExpect(jsonPath("$.totalItems").value(0))
			.andExpect(jsonPath("$.totalPages").value(0));
	}

	@Test
	void aRowOpensTheQuote() throws Exception {
		Quote quote = save(1, "600000.00", FixedClockConfiguration.TODAY);
		mvc.perform(get("/api/quotes/" + quote.getId()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.businessName").value("Business 1"));
	}

	@Test
	void refusesANegativeOrNonNumericPageUnderThePageField() throws Exception {
		mvc.perform(get("/api/quotes").param("page", "-1"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors[0].field").value("page"))
			.andExpect(jsonPath("$.errors[0].message").value("Page must be 0 or more."));
		mvc.perform(get("/api/quotes").param("page", "abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.errors[0].field").value("page"))
			.andExpect(jsonPath("$.errors[0].message").value("Page must be a number."));
	}

	// ---- T1.8: "Needs review" filter (S1.4 AC2) ----

	@Test
	void needsReviewFilterKeepsOnlyQuotesThatStillNeedAndCanGetAReview() throws Exception {
		LocalDate t = FixedClockConfiguration.TODAY;
		save(1, "600000.00", t); // needs review, valid, starts T+5 → in
		save(2, "500000.00", t); // at the limit, no review → out
		save(3, "600000.00", t.minusDays(30)); // expired (C+30 = T) → out
		save(4, "600000.00", t.minusDays(29), t.plusDays(1)); // last valid day is T → in
		save(5, "600000.00", t.minusDays(10), t.minusDays(1)); // start date T−1 has passed (D19) → out
		save(6, "600000.00", t.minusDays(10), t); // starts today → in

		mvc.perform(get("/api/quotes").param("filter", "needs-review"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.totalItems").value(3))
			.andExpect(jsonPath("$.items[*].businessName").value(contains("Business 1", "Business 6", "Business 4")))
			.andExpect(jsonPath("$.items[*].reviewStatus").value(contains("NEEDS_REVIEW", "NEEDS_REVIEW", "NEEDS_REVIEW")))
			.andExpect(jsonPath("$.items[*].state").value(contains("OPEN", "OPEN", "OPEN")));

		mvc.perform(get("/api/quotes").param("filter", "all")).andExpect(jsonPath("$.totalItems").value(6));
		mvc.perform(get("/api/quotes")).andExpect(jsonPath("$.totalItems").value(6));
	}

	@Test
	void needsReviewFilterIsPagedLikeTheFullList() throws Exception {
		for (int n = 1; n <= 12; n++) {
			save(n, n % 2 == 0 ? "600000.00" : "100000.00", FixedClockConfiguration.TODAY);
		}
		mvc.perform(get("/api/quotes").param("filter", "needs-review"))
			.andExpect(jsonPath("$.totalItems").value(6))
			.andExpect(jsonPath("$.totalPages").value(1))
			.andExpect(jsonPath("$.items[0].businessName").value("Business 12"));
	}

	@Test
	void refusesAnUnknownFilterUnderTheFilterField() throws Exception {
		mvc.perform(get("/api/quotes").param("filter", "expired"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
			.andExpect(jsonPath("$.errors[0].field").value("filter"))
			.andExpect(jsonPath("$.errors[0].message").value("Filter must be one of: all, needs-review."));
	}

}
