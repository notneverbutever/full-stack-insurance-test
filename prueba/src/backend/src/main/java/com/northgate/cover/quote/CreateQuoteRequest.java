package com.northgate.cover.quote;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.northgate.cover.rating.BusinessType;
import com.northgate.cover.shared.validation.WithinDaysFromToday;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * POST /api/quotes. Every rule is checked at once, so all field errors come back together (S1.3 AC2).
 * Names are stripped of spaces at the start and end before they are checked (D25, D12).
 */
public record CreateQuoteRequest(

		@NotBlank(message = "Business name is required.")
		@Size(max = 200, message = "Business name must be at most 200 characters.")
		String businessName,

		@NotNull(message = "Business type must be one of: Office, Retail shop, Restaurant, Workshop.")
		BusinessType businessType,

		@NotNull(message = "Insured value is required.")
		@DecimalMin(value = "10000.00", message = INSURED_VALUE_RANGE)
		@DecimalMax(value = "2000000.00", message = INSURED_VALUE_RANGE)
		@Digits(integer = 10, fraction = 2, message = "Insured value must have at most two decimals.")
		BigDecimal insuredValue,

		@NotNull(message = "Start date is required.")
		@WithinDaysFromToday(maxDays = 60, label = "Start date")
		LocalDate startDate,

		@NotBlank(message = "Your name is required.")
		@Size(max = 200, message = "Your name must be at most 200 characters.")
		String createdBy) {

	/** S1.2 AC2: both ends included. */
	static final String INSURED_VALUE_RANGE = "Insured value must be between 10,000.00 and 2,000,000.00.";

	public CreateQuoteRequest {
		businessName = strip(businessName);
		createdBy = strip(createdBy);
	}

	private static String strip(String value) {
		return value == null ? null : value.strip();
	}

}
