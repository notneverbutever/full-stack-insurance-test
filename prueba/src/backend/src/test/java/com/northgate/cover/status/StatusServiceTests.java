package com.northgate.cover.status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.sql.Connection;
import java.sql.SQLException;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

import com.northgate.cover.shared.error.ApiException;
import com.northgate.cover.shared.error.FieldError;
import com.northgate.cover.shared.error.FieldValidationException;

import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.time.BusinessClock;

class StatusServiceTests {

	private final DataSource dataSource = mock(DataSource.class);

	private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

	private static final ReviewRule LIMIT = new ReviewRule(new java.math.BigDecimal("500000.00"));

	private final BusinessClock clock = new BusinessClock(Clock.fixed(Instant.parse("2027-03-10T23:30:00Z"), ZoneOffset.UTC));

	private final StatusService service = new StatusService(dataSource, clock, LIMIT, false);

	private final StatusService demo = new StatusService(dataSource, clock, LIMIT, true);

	@Test
	void upWhenDatabaseAnswers() throws SQLException {
		Connection connection = mock(Connection.class);
		given(dataSource.getConnection()).willReturn(connection);
		given(connection.isValid(2)).willReturn(true);

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.UP, ComponentStatus.UP, TODAY, false, "500000.00"));
	}

	@Test
	void downWhenDatabaseCannotBeReached() throws SQLException {
		given(dataSource.getConnection()).willThrow(new SQLException("Connection refused"));

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.DOWN, ComponentStatus.DOWN, TODAY, false, "500000.00"));
	}

	@Test
	void downWhenConnectionIsNotValid() throws SQLException {
		Connection connection = mock(Connection.class);
		given(dataSource.getConnection()).willReturn(connection);
		given(connection.isValid(2)).willReturn(false);

		assertThat(service.current().database()).isEqualTo(ComponentStatus.DOWN);
	}

	@Test
	void reportsTodayInTheConfiguredZone() throws SQLException {
		given(dataSource.getConnection()).willThrow(new SQLException("not needed here"));
		// 23:30 UTC on 10 Mar is already 11 Mar in Madrid: the zone decides "today" (OS6)
		Clock madrid = Clock.fixed(Instant.parse("2027-03-10T23:30:00Z"), java.time.ZoneId.of("Europe/Madrid"));
		StatusService inMadrid = new StatusService(dataSource, new BusinessClock(madrid), LIMIT, false);

		assertThat(inMadrid.current().today()).isEqualTo(LocalDate.of(2027, 3, 11));
	}

	// ---- T1.9: demo date (D29) ----

	@Test
	void movesTheDateForwardWhenTheDemoClockIsOn() throws SQLException {
		given(dataSource.getConnection()).willThrow(new SQLException("not needed here"));

		StatusResponse moved = demo.moveToday(LocalDate.of(2027, 4, 9));

		assertThat(moved.today()).isEqualTo(LocalDate.of(2027, 4, 9));
		assertThat(moved.demoClockEnabled()).isTrue();
		assertThat(service.current().today()).as("one today for everyone (OS6)").isEqualTo(LocalDate.of(2027, 4, 9));
	}

	@Test
	void refusesWithConflictWhenTheDemoClockIsOffEvenForABadDate() {
		assertThatThrownBy(() -> service.moveToday(null)).isInstanceOfSatisfying(ApiException.class, ex -> {
			assertThat(ex.code()).isEqualTo("DEMO_CLOCK_DISABLED");
			assertThat(ex.status().value()).isEqualTo(409);
		});
		assertThat(clock.today()).isEqualTo(TODAY);
	}

	@Test
	void refusesTodayOrAnEarlierDateUnderTheTodayField() {
		for (LocalDate date : new LocalDate[] { TODAY, TODAY.minusDays(1) }) {
			assertThatThrownBy(() -> demo.moveToday(date)).isInstanceOfSatisfying(FieldValidationException.class,
					ex -> assertThat(ex.errors()).containsExactly(new FieldError("today", "Demo date must be after 10 Mar 2027.")));
		}
		assertThat(clock.today()).isEqualTo(TODAY);
	}

	@Test
	void refusesAMissingDate() {
		assertThatThrownBy(() -> demo.moveToday(null)).isInstanceOfSatisfying(FieldValidationException.class,
				ex -> assertThat(ex.errors()).containsExactly(new FieldError("today", "Demo date is required.")));
	}

}
