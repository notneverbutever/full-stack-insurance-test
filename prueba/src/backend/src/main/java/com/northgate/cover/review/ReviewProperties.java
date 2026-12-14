package com.northgate.cover.review;

import java.math.BigDecimal;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

/**
 * The review limit (D2, D4): property {@code northgate.review-limit}, environment variable
 * {@code NORTHGATE_REVIEW_LIMIT}. A value outside the allowed range stops the backend at start-up,
 * so a wrong limit is never used.
 */
@Validated
@ConfigurationProperties("northgate")
public record ReviewProperties(

		@NotNull(message = SETTING)
		@DecimalMin(value = "10000.00", message = SETTING)
		@DecimalMax(value = "2000000.00", message = SETTING)
		@Digits(integer = 10, fraction = 2, message = SETTING)
		BigDecimal reviewLimit) {

	static final String SETTING = "NORTHGATE_REVIEW_LIMIT must be an amount from 10,000.00 to 2,000,000.00 with at most two decimals";

}
