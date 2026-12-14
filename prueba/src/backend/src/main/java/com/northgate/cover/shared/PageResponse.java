package com.northgate.cover.shared;

import java.util.List;
import java.util.function.Function;

import org.springframework.data.domain.Page;

/** The page shape of the API contract (§1): items plus position, never Spring's own Page JSON. */
public record PageResponse<T>(List<T> items, int page, int size, long totalItems, int totalPages) {

	/** Fixed for every list (D14); the client cannot change it. */
	public static final int PAGE_SIZE = 10;

	public static <E, T> PageResponse<T> from(Page<E> page, Function<E, T> mapper) {
		return new PageResponse<>(page.getContent().stream().map(mapper).toList(), page.getNumber(), page.getSize(),
				page.getTotalElements(), page.getTotalPages());
	}

}
