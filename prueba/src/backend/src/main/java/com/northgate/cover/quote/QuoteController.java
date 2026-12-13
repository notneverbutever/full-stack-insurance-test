package com.northgate.cover.quote;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/quotes")
class QuoteController {

	private final QuoteService quoteService;

	QuoteController(QuoteService quoteService) {
		this.quoteService = quoteService;
	}

	@PostMapping
	ResponseEntity<QuoteResponse> create(@Valid @RequestBody CreateQuoteRequest request) {
		QuoteResponse quote = quoteService.create(request);
		// Relative, as in the API contract: an absolute URL built behind nginx would lose the public host and port
		return ResponseEntity.created(URI.create("/api/quotes/" + quote.id())).body(quote);
	}

	@GetMapping("/{id}")
	QuoteResponse get(@PathVariable long id) {
		return quoteService.get(id);
	}

}
