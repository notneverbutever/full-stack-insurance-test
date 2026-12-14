package com.northgate.cover.quote;

import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.review.ReviewStatus;
import com.northgate.cover.shared.Money;

/** One row of the quote list (S1.4 AC1, api-contract.html §5). */
public record QuoteSummary(long id, String businessName, BusinessType businessType, LocalDate createdOn,
		LocalDate lastValidDate, String annualPremium, ReviewStatus reviewStatus, QuoteState state) {

	static QuoteSummary from(Quote quote, LocalDate today) {
		return new QuoteSummary(quote.getId(), quote.getBusinessName(), quote.getBusinessType(), quote.getCreatedOn(),
				quote.getLastValidDate(), Money.format(quote.getAnnualPremium()), quote.reviewStatus(),
				quote.stateOn(today));
	}

}
