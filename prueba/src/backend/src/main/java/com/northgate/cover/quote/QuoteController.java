package com.northgate.cover.quote;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.northgate.cover.shared.PageResponse;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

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

	/** Quote list (S1.4), 10 per page, zero-based {@code page}; {@code filter} is all or needs-review. */
	@GetMapping
	PageResponse<QuoteSummary> list(
			@RequestParam(defaultValue = "all") @Pattern(regexp = "all|needs-review", message = QuoteFilter.ALLOWED) String filter,
			@RequestParam(defaultValue = "0") @Min(value = 0, message = "Page must be 0 or more.") int page) {
		return quoteService.list(QuoteFilter.fromValue(filter).orElseThrow(), page);
	}

	@GetMapping("/{id}")
	QuoteResponse get(@PathVariable long id) {
		return quoteService.get(id);
	}

}
