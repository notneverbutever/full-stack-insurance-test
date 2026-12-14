package com.northgate.cover.quote;

import java.time.LocalDate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface QuoteRepository extends JpaRepository<Quote, Long> {

	/**
	 * The "Needs review" filter (S1.4 AC2): needs review, still valid on {@code today} (D9), start date
	 * today or later (D19). "Not reviewed yet" is added with the review itself (Epic 6, S6.1).
	 */
	@Query("""
			select q from Quote q
			where q.needsReview = true
			  and q.lastValidDate >= :today
			  and q.startDate >= :today
			""")
	Page<Quote> findAwaitingReview(@Param("today") LocalDate today, Pageable pageable);

}
