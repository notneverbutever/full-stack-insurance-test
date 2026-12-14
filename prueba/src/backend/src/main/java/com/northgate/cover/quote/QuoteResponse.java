package com.northgate.cover.quote;

import java.time.Instant;
import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.review.ReviewStatus;
import com.northgate.cover.shared.Money;

/** QuoteDetail in the API contract (§5). {@code actions} arrives with Epic 2. */
public record QuoteResponse(long id, String businessName, BusinessType businessType, String insuredValue,
		LocalDate startDate, LocalDate termEnd, String annualPremium, String createdBy, LocalDate createdOn,
		Instant createdAt, LocalDate lastValidDate, QuoteState state, String policyNumber, Review review) {

	/** {@code reason} only when the quote needed review; {@code decision} arrives with Epic 6. */
	public record Review(ReviewStatus status, String limit, String reason, Object decision) {
	}

	static QuoteResponse from(Quote quote, LocalDate today) {
		Review review = new Review(quote.reviewStatus(), Money.format(quote.getReviewLimit()),
				quote.isNeedsReview() ? ReviewRule.reason(quote.getReviewLimit()) : null, null);
		return new QuoteResponse(quote.getId(), quote.getBusinessName(), quote.getBusinessType(),
				Money.format(quote.getInsuredValue()), quote.getStartDate(), quote.getTermEnd(),
				Money.format(quote.getAnnualPremium()), quote.getCreatedBy(), quote.getCreatedOn(),
				quote.getCreatedAt(), quote.getLastValidDate(), quote.stateOn(today), null, review);
	}

}
