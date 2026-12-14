package com.northgate.cover.shared;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** How dates and amounts are written in messages for agents (api-contract.html §2.4). */
public final class Formats {

	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);

	private Formats() {
	}

	/** 15 Mar 2027 */
	public static String date(LocalDate date) {
		return DATE.format(date);
	}

	/** 10,000.00 */
	public static String amount(BigDecimal amount) {
		DecimalFormat format = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
		return format.format(amount);
	}

}
