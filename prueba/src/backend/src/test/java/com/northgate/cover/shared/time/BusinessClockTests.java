package com.northgate.cover.shared.time;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

/** Demo date (D29): forward only, whole days, time keeps running. */
class BusinessClockTests {

	private final BusinessClock clock = new BusinessClock(
			Clock.fixed(Instant.parse("2027-03-10T09:12:44.123456789Z"), ZoneOffset.UTC));

	@Test
	void movesTodayAndNowForwardByWholeDays() {
		assertThat(clock.moveForwardTo(LocalDate.of(2027, 4, 9))).isTrue();
		assertThat(clock.today()).isEqualTo(LocalDate.of(2027, 4, 9));
		assertThat(clock.now()).isEqualTo(Instant.parse("2027-04-09T09:12:44.123456Z"));
	}

	@Test
	void movesAgainFromTheMovedDate() {
		clock.moveForwardTo(LocalDate.of(2027, 4, 9));
		assertThat(clock.moveForwardTo(LocalDate.of(2028, 3, 10))).isTrue();
		assertThat(clock.today()).isEqualTo(LocalDate.of(2028, 3, 10));
	}

	@Test
	void neverMovesBackOrStaysPut() {
		clock.moveForwardTo(LocalDate.of(2027, 4, 9));
		assertThat(clock.moveForwardTo(LocalDate.of(2027, 4, 9))).isFalse();
		assertThat(clock.moveForwardTo(LocalDate.of(2027, 3, 10))).isFalse();
		assertThat(clock.today()).isEqualTo(LocalDate.of(2027, 4, 9));
	}

	@Test
	void clearingReturnsToTheRealDate() {
		clock.moveForwardTo(LocalDate.of(2027, 4, 9));
		clock.clearDemoDate();
		assertThat(clock.today()).isEqualTo(LocalDate.of(2027, 3, 10));
	}

}
