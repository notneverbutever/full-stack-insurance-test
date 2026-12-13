package com.northgate.cover.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Amounts in API responses: a string with exactly two decimals, no exponent, no separators. */
public final class Money {

	private Money() {
	}

	public static String format(BigDecimal amount) {
		return amount.setScale(2, RoundingMode.UNNECESSARY).toPlainString();
	}

}
