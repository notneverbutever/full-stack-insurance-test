package com.northgate.cover.quote;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.review.ReviewStatus;

class QuoteTests {

	private static final LocalDate CREATED_ON = LocalDate.of(2027, 3, 10);

	private final Quote quote = Quote.create("Taller Ruiz", BusinessType.WORKSHOP, new BigDecimal("600000.00"),
			LocalDate.of(2027, 3, 15), new BigDecimal("2970.00"), new ReviewRule(new BigDecimal("500000.00")), "Ana López", CREATED_ON,
			Instant.parse("2027-03-10T09:00:00Z"));

	@Test
	void lastValidDateIsCreationPlus29() {
		// D9: the creation day is day 1 of 30
		assertThat(quote.getLastValidDate()).isEqualTo(LocalDate.of(2027, 4, 8));
	}

	@Test
	void termIsCalculatedFromTheStartDate() {
		assertThat(quote.getTermEnd()).isEqualTo(LocalDate.of(2028, 3, 14));
	}

	@Test
	void openThroughTheLastValidDateExpiredTheDayAfter() {
		assertThat(quote.stateOn(CREATED_ON)).isEqualTo(QuoteState.OPEN);
		assertThat(quote.stateOn(CREATED_ON.plusDays(29))).isEqualTo(QuoteState.OPEN);
		assertThat(quote.stateOn(CREATED_ON.plusDays(30))).isEqualTo(QuoteState.EXPIRED);
	}

	@Test
	void leapDayStartEndsOn28FebruaryNextYear() {
		// D27 / T4 at quote level (start-date window aside)
		Quote leap = Quote.create("Leap Ltd", BusinessType.OFFICE, new BigDecimal("100000.00"),
				LocalDate.of(2028, 2, 29), new BigDecimal("150.00"), new ReviewRule(new BigDecimal("500000.00")), "Ana López", LocalDate.of(2028, 1, 10),
				Instant.parse("2028-01-10T09:00:00Z"));
		assertThat(leap.getTermEnd()).isEqualTo(LocalDate.of(2029, 2, 28));
	}

	@Test
	void reviewDecisionAndLimitAreSavedAtCreation() {
		assertThat(quote.isNeedsReview()).isTrue();
		assertThat(quote.getReviewLimit()).isEqualByComparingTo("500000.00");
		assertThat(quote.reviewStatus()).isEqualTo(ReviewStatus.NEEDS_REVIEW);
	}

}
