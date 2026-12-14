package com.northgate.cover.review;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ReviewRuleTests {

	@ParameterizedTest(name = "limit {0}, insured value {1} → needs review: {2}")
	@CsvSource({
			"500000.00, 500000.00, false", // S1.5 boundary: at the limit, no review
			"500000.00, 500000.01, true", // one cent above: review
			"500000.00, 10000.00, false",
			"500000.00, 2000000.00, true",
			"750000.00, 600000.00, false", // a changed limit changes the answer, not the rule (D4)
			"750000.00, 750000.01, true" })
	void needsReviewOnlyAboveTheLimit(String limit, String insuredValue, boolean expected) {
		assertThat(new ReviewRule(new BigDecimal(limit)).needsReview(new BigDecimal(insuredValue))).isEqualTo(expected);
	}

	@Test
	void reasonNamesTheLimitItWasDecidedWith() {
		assertThat(ReviewRule.reason(new BigDecimal("500000.00")))
			.isEqualTo("Insured value above 500,000.00 — must be approved by an agent other than its creator");
		assertThat(ReviewRule.reason(new BigDecimal("750000"))).startsWith("Insured value above 750,000.00 — ");
	}

}
