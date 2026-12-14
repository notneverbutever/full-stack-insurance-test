package com.northgate.cover.rating;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RatingCalculatorTests {

	private final RatingCalculator calculator = new RatingCalculator();

	private BigDecimal premium(BusinessType type, String insuredValue) {
		return calculator.annualPremium(type, new BigDecimal(insuredValue));
	}

	@ParameterizedTest(name = "{0} {1} → {2} ({3})")
	@CsvSource(delimiter = '|', textBlock = """
			OFFICE      | 100000.00 | 150.00  | 120.00 is below the minimum
			RETAIL_SHOP | 500000.00 | 1050.00 | no loading at exactly 500,000
			WORKSHOP    | 600000.00 | 2970.00 | 2,700.00 + 10%
			OFFICE      | 512345.67 | 676.30  | rounded once at the end (D8)
			""")
	void reproducesThePoExamples(BusinessType type, String insuredValue, String expected, String why) {
		assertThat(premium(type, insuredValue)).isEqualByComparingTo(expected);
	}

	@Test
	void roundsOnceAtTheEndNotInTheMiddle() {
		// D8: rounding the base first (614.81 × 1.10 = 676.291) would give 676.29
		assertThat(premium(BusinessType.OFFICE, "512345.67")).isEqualTo(new BigDecimal("676.30"));
	}

	@ParameterizedTest(name = "{0} at 100,000.00 → {1}")
	@CsvSource(delimiter = '|', textBlock = """
			OFFICE      | 150.00
			RETAIL_SHOP | 210.00
			RESTAURANT  | 340.00
			WORKSHOP    | 450.00
			""")
	void appliesTheRateOfEachBusinessType(BusinessType type, String expected) {
		// Office 100,000 is 120.00 → raised to the 150.00 minimum
		assertThat(premium(type, "100000.00")).isEqualByComparingTo(expected);
	}

	@ParameterizedTest(name = "{0} {1} → {2}")
	@CsvSource(delimiter = '|', textBlock = """
			RESTAURANT | 500000.00  | 1700.00
			RESTAURANT | 500000.01  | 1870.00
			RESTAURANT | 2000000.00 | 7480.00
			WORKSHOP   | 2000000.00 | 9900.00
			OFFICE     | 500000.01  | 660.00
			""")
	void addsTheLoadingOnlyAbove500000(BusinessType type, String insuredValue, String expected) {
		// 500,000.01 × 3.40 ÷ 1,000 = 1,700.000034 × 1.10 = 1,870.0000374 → 1,870.00
		assertThat(premium(type, insuredValue)).isEqualByComparingTo(expected);
	}

	@ParameterizedTest(name = "{0} {1} → {2}")
	@CsvSource(delimiter = '|', textBlock = """
			OFFICE      | 10000.00  | 150.00
			WORKSHOP    | 10000.00  | 150.00
			OFFICE      | 124999.99 | 150.00
			OFFICE      | 125000.00 | 150.00
			OFFICE      | 125004.17 | 150.01
			RETAIL_SHOP | 71428.57  | 150.00
			RETAIL_SHOP | 71430.00  | 150.00
			RETAIL_SHOP | 71431.00  | 150.01
			""")
	void neverGoesBelowTheMinimum(BusinessType type, String insuredValue, String expected) {
		assertThat(premium(type, insuredValue)).isEqualByComparingTo(expected);
	}

	@ParameterizedTest(name = "{0} {1} → {2}")
	@CsvSource(delimiter = '|', textBlock = """
			RESTAURANT  | 123456.78  | 419.75
			RETAIL_SHOP | 123456.78  | 259.26
			WORKSHOP    | 1234567.89 | 6111.11
			""")
	void roundsHalfAwayFromZero(BusinessType type, String insuredValue, String expected) {
		// 419.753052 → 419.75 · 259.259238 → 259.26 · 1,234,567.89 × 4.5 ÷ 1,000 × 1.1 = 6,111.1110555 → 6,111.11
		assertThat(premium(type, insuredValue)).isEqualByComparingTo(expected);
	}

	@Test
	void roundsAHalfCentUp() {
		// Retail shop 71,450.00 × 2.10 ÷ 1,000 = 150.045 → 150.05 (half away from zero, D7)
		assertThat(premium(BusinessType.RETAIL_SHOP, "71450.00")).isEqualTo(new BigDecimal("150.05"));
	}

	@Test
	void alwaysReturnsTwoDecimals() {
		assertThat(premium(BusinessType.RETAIL_SHOP, "500000.00").scale()).isEqualTo(2);
		assertThat(premium(BusinessType.OFFICE, "10000").scale()).isEqualTo(2);
	}

	@Test
	void sameInputAlwaysGivesTheSamePremium() {
		BigDecimal first = premium(BusinessType.WORKSHOP, "600000.00");
		assertThat(premium(BusinessType.WORKSHOP, "600000.00")).isEqualTo(first);
		assertThat(premium(BusinessType.WORKSHOP, "600000")).isEqualTo(first);
	}

	@Test
	void refusesMissingOrNonPositiveInput() {
		assertThatNullPointerException().isThrownBy(() -> calculator.annualPremium(null, BigDecimal.TEN));
		assertThatNullPointerException().isThrownBy(() -> calculator.annualPremium(BusinessType.OFFICE, null));
		assertThatIllegalArgumentException().isThrownBy(() -> premium(BusinessType.OFFICE, "0"));
	}

}
