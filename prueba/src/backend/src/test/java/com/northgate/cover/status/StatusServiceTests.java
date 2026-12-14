package com.northgate.cover.status;

import static org.assertj.core.api.Assertions.assertThat;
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

import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.time.BusinessClock;

class StatusServiceTests {

	private final DataSource dataSource = mock(DataSource.class);

	private static final LocalDate TODAY = LocalDate.of(2027, 3, 10);

	private static final ReviewRule LIMIT = new ReviewRule(new java.math.BigDecimal("500000.00"));

	private final StatusService service = new StatusService(dataSource,
			new BusinessClock(Clock.fixed(Instant.parse("2027-03-10T23:30:00Z"), ZoneOffset.UTC)), LIMIT);

	@Test
	void upWhenDatabaseAnswers() throws SQLException {
		Connection connection = mock(Connection.class);
		given(dataSource.getConnection()).willReturn(connection);
		given(connection.isValid(2)).willReturn(true);

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.UP, ComponentStatus.UP, TODAY, "500000.00"));
	}

	@Test
	void downWhenDatabaseCannotBeReached() throws SQLException {
		given(dataSource.getConnection()).willThrow(new SQLException("Connection refused"));

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.DOWN, ComponentStatus.DOWN, TODAY, "500000.00"));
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
		StatusService inMadrid = new StatusService(dataSource, new BusinessClock(madrid), LIMIT);

		assertThat(inMadrid.current().today()).isEqualTo(LocalDate.of(2027, 3, 11));
	}

}
