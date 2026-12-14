package com.northgate.cover.quote;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.northgate.cover.rating.RatingCalculator;
import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.time.BusinessClock;

@Service
public class QuoteService {

	private final QuoteRepository quotes;

	private final RatingCalculator ratingCalculator;

	private final ReviewRule reviewRule;

	private final BusinessClock clock;

	QuoteService(QuoteRepository quotes, RatingCalculator ratingCalculator, ReviewRule reviewRule,
			BusinessClock clock) {
		this.quotes = quotes;
		this.ratingCalculator = ratingCalculator;
		this.reviewRule = reviewRule;
		this.clock = clock;
	}

	@Transactional
	public QuoteResponse create(CreateQuoteRequest request) {
		Quote quote = Quote.create(request.businessName(), request.businessType(), request.insuredValue(),
				request.startDate(), ratingCalculator.annualPremium(request.businessType(), request.insuredValue()),
				reviewRule, request.createdBy(), clock.today(), clock.now());
		return QuoteResponse.from(quotes.save(quote), clock.today());
	}

	@Transactional(readOnly = true)
	public QuoteResponse get(long id) {
		return quotes.findById(id)
			.map(quote -> QuoteResponse.from(quote, clock.today()))
			.orElseThrow(() -> new QuoteNotFoundException(id));
	}

}
