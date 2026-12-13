package com.northgate.cover.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** POST /api/quotes. Value ranges and boundaries are checked in T1.3. */
public record CreateQuoteRequest(
		@NotBlank(message = "Business name is required.") String businessName,
		@NotNull(message = "Business type must be one of: Office, Retail shop, Restaurant, Workshop.") BusinessType businessType,
		@NotNull(message = "Insured value is required.") BigDecimal insuredValue,
		@NotNull(message = "Start date is required.") LocalDate startDate,
		@NotBlank(message = "Your name is required.") String createdBy) {
}
