package com.northgate.cover.quote;

import org.springframework.http.HttpStatus;

import com.northgate.cover.shared.error.ApiException;

class QuoteNotFoundException extends ApiException {

	static final String CODE = "QUOTE_NOT_FOUND";

	QuoteNotFoundException(long id) {
		super(HttpStatus.NOT_FOUND, CODE, "Quote " + id + " does not exist.");
	}

}
