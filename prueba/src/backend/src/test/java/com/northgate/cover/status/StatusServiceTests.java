package com.northgate.cover.status;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.junit.jupiter.api.Test;

class StatusServiceTests {

	private final DataSource dataSource = mock(DataSource.class);

	private final StatusService service = new StatusService(dataSource);

	@Test
	void upWhenDatabaseAnswers() throws SQLException {
		Connection connection = mock(Connection.class);
		given(dataSource.getConnection()).willReturn(connection);
		given(connection.isValid(2)).willReturn(true);

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.UP, ComponentStatus.UP));
	}

	@Test
	void downWhenDatabaseCannotBeReached() throws SQLException {
		given(dataSource.getConnection()).willThrow(new SQLException("Connection refused"));

		assertThat(service.current()).isEqualTo(new StatusResponse(ComponentStatus.DOWN, ComponentStatus.DOWN));
	}

	@Test
	void downWhenConnectionIsNotValid() throws SQLException {
		Connection connection = mock(Connection.class);
		given(dataSource.getConnection()).willReturn(connection);
		given(connection.isValid(2)).willReturn(false);

		assertThat(service.current().database()).isEqualTo(ComponentStatus.DOWN);
	}

}
