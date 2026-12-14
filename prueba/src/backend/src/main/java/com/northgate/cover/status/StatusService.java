package com.northgate.cover.status;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.northgate.cover.review.ReviewRule;
import com.northgate.cover.shared.Money;
import com.northgate.cover.shared.time.BusinessClock;

@Service
public class StatusService {

	private static final Logger log = LoggerFactory.getLogger(StatusService.class);

	private static final int VALIDATION_TIMEOUT_SECONDS = 2;

	private final DataSource dataSource;

	private final BusinessClock clock;

	private final ReviewRule reviewRule;

	StatusService(DataSource dataSource, BusinessClock clock, ReviewRule reviewRule) {
		this.dataSource = dataSource;
		this.clock = clock;
		this.reviewRule = reviewRule;
	}

	public StatusResponse current() {
		return StatusResponse.of(databaseReachable() ? ComponentStatus.UP : ComponentStatus.DOWN, clock.today(),
				Money.format(reviewRule.limit()));
	}

	private boolean databaseReachable() {
		try (Connection connection = dataSource.getConnection()) {
			return connection.isValid(VALIDATION_TIMEOUT_SECONDS);
		}
		catch (SQLException ex) {
			log.warn("Database unreachable: {}", ex.getMessage());
			return false;
		}
	}

}
