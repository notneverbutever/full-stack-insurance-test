package com.northgate.cover.review;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

/** S1.5 AC4 / D4: the limit is one setting; a wrong value stops the start-up instead of being used. */
class ReviewPropertiesTests {

	private final ApplicationContextRunner runner = new ApplicationContextRunner()
		.withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
		.withUserConfiguration(ReviewConfiguration.class);

	@Test
	void theRuleUsesTheConfiguredLimit() {
		runner.withPropertyValues("northgate.review-limit=750000.00")
			.run(context -> assertThat(context.getBean(ReviewRule.class).limit())
				.isEqualByComparingTo(new BigDecimal("750000.00")));
	}

	@ParameterizedTest(name = "limit {0} is accepted")
	@ValueSource(strings = { "10000.00", "2000000.00", "500000" })
	void acceptsLimitsInsideTheInsuredValueRange(String limit) {
		runner.withPropertyValues("northgate.review-limit=" + limit).run(context -> assertThat(context).hasNotFailed());
	}

	@ParameterizedTest(name = "limit {0} stops the start-up")
	@ValueSource(strings = { "9999.99", "2000000.01", "500000.001", "-1" })
	void refusesLimitsOutsideTheRange(String limit) {
		runner.withPropertyValues("northgate.review-limit=" + limit)
			.run(context -> assertThat(context).hasFailed()
				.getFailure()
				.rootCause()
				.hasMessageContaining("NORTHGATE_REVIEW_LIMIT must be an amount from 10,000.00 to 2,000,000.00"));
	}

	@Test
	void aMissingLimitStopsTheStartUp() {
		runner.run(context -> assertThat(context).hasFailed());
	}

}
