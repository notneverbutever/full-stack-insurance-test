package com.northgate.cover.quote;

import java.time.LocalDate;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.northgate.cover.rating.RatingCalculator;
import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.PageResponse;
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

	/** Newest created first; equal times fall back to the newest id, so pages are stable (S1.4 AC3). */
	private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

	@Transactional(readOnly = true)
	public PageResponse<QuoteSummary> list(QuoteFilter filter, int page) {
		LocalDate today = clock.today();
		PageRequest request = PageRequest.of(page, PageResponse.PAGE_SIZE, NEWEST_FIRST);
		var found = switch (filter) {
			case ALL -> quotes.findAll(request);
			case NEEDS_REVIEW -> quotes.findAwaitingReview(today, request);
		};
		return PageResponse.from(found, quote -> QuoteSummary.from(quote, today));
	}

	@Transactional(readOnly = true)
	public QuoteResponse get(long id) {
		return quotes.findById(id)
			.map(quote -> QuoteResponse.from(quote, clock.today()))
			.orElseThrow(() -> new QuoteNotFoundException(id));
	}

}
