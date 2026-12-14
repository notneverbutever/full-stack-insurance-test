package com.northgate.cover.rating;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Annual premium by the statement's rating rules (S1.1). Pure domain class: no Spring, no database.
 * <ol>
 * <li>insured value ÷ 1,000 × rate for the business type;</li>
 * <li>above 500,000.00 (not at it), add a 10% large-value loading;</li>
 * <li>round once, to two decimals, half away from zero (D7, D8);</li>
 * <li>never lower than 150.00.</li>
 * </ol>
 * The insured value range (10,000.00–2,000,000.00) is checked where the value is entered, not here.
 */
public final class RatingCalculator {

	/** Fixed by the statement; independent of the review limit (D4). */
	public static final BigDecimal LARGE_VALUE_THRESHOLD = new BigDecimal("500000.00");

	static final BigDecimal LARGE_VALUE_LOADING = new BigDecimal("1.10");

	public static final BigDecimal MINIMUM_PREMIUM = new BigDecimal("150.00");

	private static final BigDecimal THOUSAND = new BigDecimal("1000");

	/** {@link RoundingMode#HALF_UP} rounds half away from zero, for negative amounts too (A7). */
	private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

	public BigDecimal annualPremium(BusinessType businessType, BigDecimal insuredValue) {
		Objects.requireNonNull(businessType, "businessType");
		Objects.requireNonNull(insuredValue, "insuredValue");
		if (insuredValue.signum() <= 0) {
			throw new IllegalArgumentException("Insured value must be positive: " + insuredValue);
		}
		// Exact arithmetic: ÷ 1,000 and × 1.10 never need rounding, so the only rounding is the final one (D8)
		BigDecimal premium = insuredValue.multiply(businessType.ratePerThousand()).divide(THOUSAND);
		if (insuredValue.compareTo(LARGE_VALUE_THRESHOLD) > 0) {
			premium = premium.multiply(LARGE_VALUE_LOADING);
		}
		return premium.setScale(2, ROUNDING).max(MINIMUM_PREMIUM);
	}

}
