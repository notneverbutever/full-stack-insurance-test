package com.northgate.cover.quote;

import java.util.Arrays;
import java.util.Optional;

/** Values of {@code ?filter=} on the quote list (api-contract.html §5). */
public enum QuoteFilter {

	ALL("all"), NEEDS_REVIEW("needs-review");

	static final String ALLOWED = "Filter must be one of: all, needs-review.";

	private final String value;

	QuoteFilter(String value) {
		this.value = value;
	}

	static Optional<QuoteFilter> fromValue(String value) {
		return Arrays.stream(values()).filter(filter -> filter.value.equals(value)).findFirst();
	}

}
