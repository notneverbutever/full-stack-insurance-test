package com.northgate.cover.shared.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermTests {

	@ParameterizedTest(name = "{0} → {1} ({2} days)")
	@CsvSource(delimiter = '|', textBlock = """
			2027-03-15 | 2028-03-14 | 366 | S1.2 AC8 example; includes 29 Feb 2028 (D5)
			2027-01-01 | 2027-12-31 | 365 | calendar year
			2027-02-28 | 2028-02-27 | 365 | does not include 29 Feb 2028
			2028-02-28 | 2029-02-27 | 366 | includes 29 Feb 2028
			2028-02-29 | 2029-02-28 | 366 | D27: leap day → ends 28 Feb, whole of February covered
			2028-03-01 | 2029-02-28 | 365 | day after a leap day
			2027-12-31 | 2028-12-30 | 366 | year end, includes 29 Feb 2028
			""")
	void endsTheDayBeforeTheSameDateOneYearLater(LocalDate start, LocalDate expectedEnd, long expectedDays, String why) {
		Term term = Term.startingOn(start);
		assertThat(term.start()).isEqualTo(start);
		assertThat(term.end()).isEqualTo(expectedEnd);
		assertThat(term.days()).isEqualTo(expectedDays);
	}

}
