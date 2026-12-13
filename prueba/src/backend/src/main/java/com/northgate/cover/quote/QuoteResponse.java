package com.northgate.cover.quote;

import java.time.Instant;
import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.shared.Money;

/** QuoteDetail in the API contract (§5). {@code review} and {@code actions} arrive with T1.5 and Epic 2. */
public record QuoteResponse(long id, String businessName, BusinessType businessType, String insuredValue,
		LocalDate startDate, LocalDate termEnd, String annualPremium, String createdBy, LocalDate createdOn,
		Instant createdAt, LocalDate lastValidDate, QuoteState state, String policyNumber) {

	static QuoteResponse from(Quote quote, LocalDate today) {
		return new QuoteResponse(quote.getId(), quote.getBusinessName(), quote.getBusinessType(),
				Money.format(quote.getInsuredValue()), quote.getStartDate(), quote.getTermEnd(),
				Money.format(quote.getAnnualPremium()), quote.getCreatedBy(), quote.getCreatedOn(),
				quote.getCreatedAt(), quote.getLastValidDate(), quote.stateOn(today), null);
	}

}
