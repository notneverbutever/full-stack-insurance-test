package com.northgate.cover.review;

import java.math.BigDecimal;
import java.util.Objects;

import com.northgate.cover.shared.Formats;

/**
 * R07: a quote whose insured value is <strong>above</strong> the review limit needs review by an agent
 * other than its creator (D1, D2). Pure domain class (A5). The limit is a setting (D4, §11 of the API
 * contract); the rule itself does not change when the limit does.
 */
public final class ReviewRule {

	private final BigDecimal limit;

	public ReviewRule(BigDecimal limit) {
		this.limit = Objects.requireNonNull(limit, "limit");
	}

	public BigDecimal limit() {
		return limit;
	}

	/** At the limit: no review. One cent above: review (S1.5 boundary cases). */
	public boolean needsReview(BigDecimal insuredValue) {
		return insuredValue.compareTo(limit) > 0;
	}

	/**
	 * The reason shown with the "Needs review" mark (S1.6 AC1), built from the limit saved with the quote,
	 * so it stays correct after the setting changes (D21, flag T3).
	 */
	public static String reason(BigDecimal savedLimit) {
		return "Insured value above " + Formats.amount(savedLimit)
				+ " — must be approved by an agent other than its creator";
	}

}
